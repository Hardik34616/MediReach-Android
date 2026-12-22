# MediReach customer experience

This pass retains the approved Manrope typography, palette, artwork and primary layouts. The floating tab bar samples the scrolling content on Android 12 and newer. Android 11 uses a translucent surface. The medicine information tabs share the glass treatment and keep accessibility selection semantics.

## Screen review

| Screen | Risk identified and change |
| --- | --- |
| Welcome | Kept the approved layout. Phone and sign-up now open full screens instead of small dialogs. |
| Phone and OTP | Avoided ambiguous sign-in errors. Existing and unknown accounts have a route forward, the number stays editable, and the six-digit mock code is visible. |
| Profile setup and editing | Replaced the fixed avatar with a portrait chooser and immediate preview. |
| Home | Preserved the approved editorial header and pharmacy photos. Restored the floating dock with scroll clearance. |
| Medicines | Kept each product row actionable with a direct add button, prescription status and a sold-out state. |
| Categories | Long chip rows can bury departments. The category browser uses real pack images from the local catalogue and counts calculated from inventory. |
| Medicine details | Restored the segmented glass treatment. Kept the pack description, price and stepper, with an honest empty review state. |
| Cart | A file alone no longer unlocks checkout. Changes to prescription quantities invalidate the previous approval. |
| Prescription | Distinguished attachment from submission, pending review and approval. Files stay local, and an example is available without personal information. |
| Addresses | The active address appears first and is explicitly marked. The editor separates street, locality and PIN. |
| Checkout | Shows a complete total and requires deliberate payment selection. Never asks for payment credentials. |
| Confirmation | Confirms exactly what happened with an order number and an explicit simulation notice. |
| Order history and tracking | Each order opens its own timestamped progress view. The demo advances every minute without claiming real courier coordinates. |
| Profile and settings | Replaced the temporary-session message with local data retention information. Haptics and in-app updates have independent controls. |

## Local demonstration

Use Google for the seeded demonstration profile or Sign up for a new local account. For the prescription path, add Cardova, open the cart, select Upload prescription, use the demo prescription and submit it. The mock pharmacist approves after 3.5 seconds. This timer does not examine medical content. Only use sample files and fictional account details. The app stores per-account mock data locally and removes the private attachment after a prescription order. No real pharmacy, text message, payment or dispatch service is connected.

## Research

[Apollo 24/7](https://www.apollo247.com/aboutus) illustrates a quick pharmacy catalogue with multiple healthcare departments. Its [upload flow](https://www.apollo247.com/upload-prescription) informed the separate picker and address steps. [Tata 1mg’s order stages](https://www.1mg.com/trust-transparency/order-status-explained-8) informed the separation of review, confirmation, packing and delivery. MediReach uses a stricter pre-checkout gate for its demonstration. Prices, availability, categories, review flags and delivery times are illustrative.
