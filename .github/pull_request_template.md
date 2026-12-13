## Jira item
KAN-

## Summary
<!-- What changed and why, in 1-3 sentences. -->

## How it was tested
<!-- Commands you ran and their result, for example:
`./mvnw verify` -> Tests run: 12, Failures: 0
`npm run lint` and `npm run build` -> no errors
For document-only changes, write "Document only, no code change". -->

## TDD evidence (only for items with business rules)
<!-- One line per cycle. Delete this section if the item has no business rule. -->
| Rule / test | Red commit | Green commit | Refactor commit |
|-------------|------------|--------------|-----------------|
|             |            |              |                 |

## Self-review (before requesting review)
- [ ] I checked every acceptance criterion of the Jira item one by one
- [ ] Requirement and item IDs (REQ, CR, KAN) are correct
- [ ] Traceability matrix updated (`docs/02-srs.md` §12, for code items)
- [ ] The branch is up to date with `main`
- [ ] CI is green on this pull request

## Definition of Done (`docs/00-working-agreement.md` §5)
- [ ] The acceptance criteria are met
- [ ] Business rules were developed test-first and the Red-Green-Refactor commits are kept in the branch
- [ ] Tests pass locally and in CI
- [ ] Approved by another member (the author does not review their own pull request)
- [ ] Related documents are updated
- [ ] No unresolved critical defect blocks the intended use
