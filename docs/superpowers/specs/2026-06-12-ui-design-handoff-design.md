# UI Design Handoff Spec

Date: 2026-06-12

## Goal

Create a complete UI design handoff for the 2026 FIFA World Cup data platform, covering both the public user-facing product and the backend admin system.

## Source Assets

- User-facing UI images: `docs/ui-concepts/frontend/`
- Admin UI images: `docs/ui-concepts/admin-images/`
- Formal handoff docs: `docs/ui-design/`

## Delivered Structure

- `docs/ui-design/README.md`: delivery entry point and asset index
- `docs/ui-design/visual-system.md`: colors, typography, layout, chart and accessibility rules
- `docs/ui-design/frontend-pages.md`: public user-side page specifications
- `docs/ui-design/admin-pages.md`: admin-side page specifications
- `docs/ui-design/components-states.md`: reusable component and state rules
- `docs/ui-design/developer-handoff.md`: route map, implementation notes, component split and acceptance checklist

## Scope

The handoff defines a high-fidelity concept direction and implementation-ready specifications. It does not include production frontend code because the current repository contains design resources and scripts only.

## Decisions

- Public UI keeps the dark premium sports data style.
- Admin UI uses a light main workspace with navy navigation and header framing.
- Each generated UI page remains a standalone PNG, not a stitched overview.
- `admin-images/` is the recommended backend visual source; root-level legacy PNGs under `docs/ui-concepts/` are only structural reference.

## Open Product Decisions

- Final language strategy: Chinese, English, or mixed.
- Whether admin mobile support is required beyond lightweight review.
- Exact approval depth for publishing.
- Realtime data refresh intervals.
- AI-assisted review policy and automation limits.
