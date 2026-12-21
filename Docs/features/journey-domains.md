# Journey Domains

**Status:** Partial

GoPrepared is meant to cover any preparation: a place, an event, a sport, a procedure, an exam, a government process, a life milestone. Domains are journey types and subtypes.

## Types in the product spec

Travel, Health, Sports, Education, Career, Government, Events, Finance, Personal.

Example subtypes:

| Type | Subtypes |
|------|----------|
| Travel | Vacation, Business Travel, Pilgrimage |
| Health | Medical Procedure, Surgery, Diagnostic Test |
| Sports | Marathon, 10K Run, Cycling |

## What users can prepare for today

**Runtime AI** can classify a free-text query into a type even when no template exists (for example First International Flight or Schengen Visa Interview).

**Static catalog** currently seeds about 90 templates:

| Domain | Count | Examples |
|--------|------:|----------|
| Travel | 25 | Paris, Tokyo, Bali, Maldives, Kenya Safari, Swiss Alps |
| Sports | 15 | Full marathon, 10K, triathlon, century ride, ski season |
| Health | 25 | Angiogram, colonoscopy, MRI, knee replacement, LASIK, chemotherapy |
| Education | 25 | GRE, GMAT, UPSC, bar exam, AWS, NCLEX, study abroad |

Explore category tiles also include **Career** and **Finance**, with graph topics such as Job Interview, Resume Refresh, Emergency Fund, and Tax Filing. Those hubs do not yet have full journey template sets.

## Spec examples

- Vacation to Bali
- Vizag 10K Run
- Angiogram Procedure
- GRE Exam
- First International Flight
- Schengen Visa Interview

Home chips cover Bali, Vizag 10K, and angiogram.

## Gaps

- Government, Events, and Personal are in the roadmap; they are not catalog hubs yet.
- Business Travel exists as a subtype node without dedicated templates.
- Some sports templates reuse a coarse subtype label.

## Related

- [Journey classification](journey-classification.md)
- [Explore](explore-knowledge.md)
- [Offline content generation](offline-content-generation.md)
