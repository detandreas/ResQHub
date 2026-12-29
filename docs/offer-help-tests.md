# Offer Help – integration checks

The route is `/ismgroup35/resqhub/offer?need=<id>` on a Tomcat deployment.
Use test accounts and a test need (e.g. 10 items, two future time slots).
Let N be that need id, S one of its future slot ids and C the signed-in contributor id.
Do not run destructive tests against real relief data.

| # | Page / menu | Input / action | Expected result |
|---|---|---|---|
| 1 | Home / Disaster Details | Select Offer help as contributor | Form for N shows need, quantities, delivery location, future slots and prefilled contact details. |
| 2 | Offer help | Quantity 3, valid contact details, S | One new pending pledge, confirmation with its reference and selected delivery time; available quantity decreases by 3. |
| 3 | Confirmation | Refresh | No new pledge; same confirmation in the session. |
| 4 | Offer help | Empty full name, invalid email, missing phone or missing slot | Validation message; no row inserted. |
| 5 | Offer help | Zero, negative or fractional quantity | Validation message; no row inserted. |
| 6 | Offer help | Quantity greater than current remaining quantity (including stale form after another offer) | Validation message; no row inserted. |
| 7 | Offer help | Slot from another need or expired/deleted slot (submit a stale or modified form) | Validation message; no row inserted. |
| 8 | Offer help | Guest selects Offer help; registers as contributor (or signs in via Register) | Return to N; no pledge created until Submit offer. |
| 9 | Offer help | Organization representative opens offer URL or submits POST | HTTP 403; no row inserted. |
| 10 | Offer help | Invalid/missing need id; use malformed and nonexistent ids | HTTP 404 rather than a pledge. |
| 11 | Two contributor sessions | Two simultaneous offers of 7 for a need with 10 available | Only one succeeds; available never becomes negative. |
| 12 | Offer help | Missing or invalid form token | No row inserted; form asks user to try again. |

## Read-only database verification

Use actual test ids in these queries (the placeholders below are examples).

```sql
SELECT id, datetime, quantity, status, need_id, citizen_id, timeslot_id
FROM pledge WHERE need_id = 12 ORDER BY id DESC;

SELECT n.id, n.quantity,
       COALESCE(SUM(CASE WHEN p.status IN ('pending','received') THEN p.quantity ELSE 0 END), 0) as committed,
       n.quantity - COALESCE(SUM(CASE WHEN p.status IN ('pending','received') THEN p.quantity ELSE 0 END), 0) as available
FROM need n LEFT JOIN pledge p ON p.need_id = n.id
WHERE n.id = 12 GROUP BY n.id, n.quantity;
```

These are expected-result cases for section 6 of the deliverable, not a record of tests on the university database.

## Integration contract

- GET `offer?need=N`; POST `offer` with `need`, `quantity`, `slot` (timeslot id), contact fields and form token.
- Pledges are recorded with status `pending`. Existing dashboard totals already count pending and received rows.
- `PledgeDAO.count` remains unchanged; the incoming-offers implementation can extend the DAO with organization-scoped list and status-update methods.
- `citizen_id` is the authenticated contributor's database id, not a form parameter.
- `datetime` is the submission timestamp; use the associated `timeslot.datetime` for the actual delivery appointment.
- Quantities are positive whole units, consistent with the publish-need form.
