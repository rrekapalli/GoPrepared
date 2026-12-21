import json
from datetime import datetime, timezone
from pathlib import Path

import typer
from rich import print

from goprepared_content.config import OUTPUT_DIR
from goprepared_content.generators.community_seeds import generate_community
from goprepared_content.generators.journey_templates import generate_all as generate_journeys
from goprepared_content.generators.knowledge_seed import (
    generate_categories,
    generate_knowledge,
    generate_trending,
)
from goprepared_content.schemas.ai import CommunityInsight, KnowledgeEdge, KnowledgeNode

app = typer.Typer(help="GoPrepared offline static content generator")

CONTRACTS_DIR = Path(__file__).resolve().parents[2] / "contracts" / "ai"


def _write_json(path: Path, data: object) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2), encoding="utf-8")


@app.command()
def all() -> None:
    """Generate all static content seeds."""
    journeys = generate_journeys()
    templates_dir = OUTPUT_DIR / "journey-templates"
    templates_dir.mkdir(parents=True, exist_ok=True)
    keep = {f"{j['templateKey']}.json" for j in journeys}
    for stale in templates_dir.glob("*.json"):
        if stale.name not in keep:
            stale.unlink()
    for j in journeys:
        _write_json(templates_dir / f"{j['templateKey']}.json", j)

    _write_json(OUTPUT_DIR / "knowledge" / "graph.json", generate_knowledge())
    _write_json(OUTPUT_DIR / "categories" / "catalog.json", generate_categories())
    _write_json(OUTPUT_DIR / "knowledge" / "trending.json", generate_trending())
    _write_json(OUTPUT_DIR / "community" / "featured.json", generate_community())

    manifest = {
        "version": "1.0.0",
        "generatedAt": datetime.now(timezone.utc).isoformat(),
        "journeyTemplates": len(journeys),
    }
    _write_json(OUTPUT_DIR / "manifest.json", manifest)
    print(f"[green]Generated content in {OUTPUT_DIR}[/green]")


def _load_schema(name: str) -> dict | None:
    path = CONTRACTS_DIR / name
    if not path.exists():
        return None
    return json.loads(path.read_text(encoding="utf-8"))


def _validate_schema(instance: dict, schema: dict | None, label: str, errors: list[str]) -> None:
    if schema is None:
        return
    try:
        import jsonschema
    except ImportError:
        return
    try:
        jsonschema.validate(instance, schema)
    except jsonschema.ValidationError as exc:
        errors.append(f"{label}: {exc.message}")


@app.command()
def validate() -> None:
    """Validate seed files, counts, and schema shapes."""
    errors: list[str] = []
    required = [
        OUTPUT_DIR / "manifest.json",
        OUTPUT_DIR / "knowledge" / "graph.json",
        OUTPUT_DIR / "knowledge" / "trending.json",
        OUTPUT_DIR / "categories" / "catalog.json",
        OUTPUT_DIR / "community" / "featured.json",
    ]
    for path in required:
        if not path.exists():
            errors.append(f"missing {path}")

    templates_dir = OUTPUT_DIR / "journey-templates"
    templates = list(templates_dir.glob("*.json")) if templates_dir.exists() else []
    if len(templates) < 90:
        errors.append(f"expected at least 90 journey templates, found {len(templates)}")

    domains = {p.name.split("-")[0] for p in templates}
    for domain in ("travel", "sports", "health", "education", "career", "finance", "government", "events", "personal"):
        if domain not in domains:
            errors.append(f"missing templates for domain {domain}")

    for path in templates:
        payload = json.loads(path.read_text(encoding="utf-8"))
        if "classification" not in payload or "cards" not in payload:
            errors.append(f"{path.name} missing classification/cards")
        if not payload.get("checklist"):
            errors.append(f"{path.name} missing checklist array")
        for card in payload.get("cards", []):
            _validate_schema(card, _load_schema("PreparationCard.schema.json"), f"{path.name} card", errors)

    graph_path = OUTPUT_DIR / "knowledge" / "graph.json"
    if graph_path.exists():
        graph = json.loads(graph_path.read_text(encoding="utf-8"))
        if len(graph.get("nodes", [])) < 100:
            errors.append("knowledge graph has fewer than 100 nodes")
        node_schema = _load_schema("KnowledgeNode.schema.json")
        edge_schema = _load_schema("KnowledgeEdge.schema.json")
        for node in graph.get("nodes", []):
            KnowledgeNode.model_validate(node)
            _validate_schema(node, node_schema, f"node {node.get('name')}", errors)
        for edge in graph.get("edges", []):
            KnowledgeEdge.model_validate(edge)
            _validate_schema(edge, edge_schema, f"edge {edge.get('sourceName')}", errors)

    community_path = OUTPUT_DIR / "community" / "featured.json"
    if community_path.exists():
        insights = json.loads(community_path.read_text(encoding="utf-8"))
        if len(insights) < 7:
            errors.append(f"expected at least 7 community seeds, found {len(insights)}")
        insight_schema = _load_schema("CommunityInsight.schema.json")
        for insight in insights:
            CommunityInsight.model_validate(insight)
            _validate_schema(insight, insight_schema, insight.get("title", "insight"), errors)

    if errors:
        for err in errors[:40]:
            print(f"[red]{err}[/red]")
        raise typer.Exit(code=1)
    print("[green]All seed files, counts, and schemas validated.[/green]")


if __name__ == "__main__":
    app()
