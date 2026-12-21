from goprepared_content.generators.community_seeds import generate_community
from goprepared_content.generators.journey_templates import generate_all
from goprepared_content.generators.knowledge_seed import generate_categories, generate_knowledge


def test_journey_templates_have_cards():
    templates = generate_all()
    assert len(templates) >= 90
    for t in templates:
        assert "classification" in t
        assert len(t["cards"]) >= 2


def test_all_domains_and_checklists():
    templates = generate_all()
    types = {t["classification"]["journeyType"] for t in templates}
    for domain in ("Travel", "Sports", "Health", "Education", "Career", "Finance", "Government", "Events", "Personal"):
        assert domain in types
    subtypes = {t["classification"]["journeySubtype"] for t in templates}
    assert "Business Travel" in subtypes
    assert "Pilgrimage" in subtypes
    for t in templates:
        assert t.get("checklist"), t["templateKey"]


def test_knowledge_graph_size():
    graph = generate_knowledge()
    assert len(graph["nodes"]) >= 100
    assert len(graph["edges"]) >= 100
    names = {n["name"] for n in graph["nodes"]}
    for hub in ("Government", "Events", "Personal", "Career", "Finance"):
        assert hub in names


def test_community_seed_count():
    insights = generate_community()
    assert len(insights) >= 7
    contexts = {i["journeyContext"] for i in insights}
    assert "TRAVEL|VACATION|BALI" in contexts
    assert "SPORTS|10K RUN|VIZAG" in contexts


def test_categories_include_nine_domains():
    names = {c["name"] for c in generate_categories()}
    assert names == {
        "Travel",
        "Sports",
        "Education",
        "Health",
        "Career",
        "Finance",
        "Government",
        "Events",
        "Personal",
    }
