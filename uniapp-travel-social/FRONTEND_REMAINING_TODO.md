# AI Route Frontend Remaining TODO

## Done in this round

- [x] Route list item click now opens route detail page.
  - file: `routePages/route-list.vue`
- [x] Route detail page refactored to a stable, compilable implementation.
  - Added AI deep-plan entry button -> `/routePages/route-create?routeId=...`
  - Added recommended hotel cards + jump to hotel detail/list
  - Added recommended food cards + jump to food detail/list
  - Kept booking flow `/routeOrder/createOrder`
  - file: `routePages/route-detail.vue`
- [x] AI chat route generation main chain connected.
  - Detect route-planning intent in question
  - Call `/ai/route/generate`
  - Call `/route/batchCreateByAI`
  - Auto jump to `/routePages/route-list?fromAI=1&sessionId=...&dest=...`
  - `goItinerary()` now prioritizes latest AI route session link
  - file: `homePages/aiChat/aiChat.vue`

## Remaining TODO (not finished yet)

### 1. Backend + Frontend joint enhancement for detail payload

- [x] Extend `/route/detail/{id}` to directly return expanded objects:
  - `relatedHotels: []`
  - `relatedFoods: []`
  - `relatedPois: []`
- [x] Route detail page switched to use direct payload first, then fallback list query.

### 2. AI deep planning API unification

- [x] Add unified API: `POST /ai/itinerary/generate`
- [x] Replace `route-create.vue` deep-plan call `/bigModel/{text}` with the unified endpoint.
- [ ] Keep save flow `/itinerary/save`, and continue standardizing input/output JSON schema.

### 3. Route search-first policy (Local > AI > External)

- [x] Add route search endpoint `/route/search`.
- [x] In `aiChat.vue`, execute:
  1) route search first
  2) miss -> AI generate
  3) save batch
  4) jump to route list
- [ ] Add external API fallback branch (currently local -> AI is complete, external补源仍待完善).

### 4. Data loop and observability

- [ ] Add `requestKey` trace in frontend request context for idempotent tracking.
- [ ] Add route generation metrics:
  - local hit rate
  - AI fallback rate
  - save success rate
- [ ] Add error classification toast and retry entry for generation chain.

### 5. UX consistency cleanup

- [ ] Normalize text encoding in old pages (existing mojibake comments/text still exist in parts of project).
- [ ] Route list / route detail / route create visual tokens unify (spacing, radius, buttons).
- [ ] Add empty-state guidance when no recommended hotel/food found.

## Suggested implementation order

1. metrics + retry UX
2. external API fallback branch in route generation
3. UI consistency cleanup
4. continue standardizing itinerary save schema
