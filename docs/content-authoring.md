# Writing a bank

Edit the UTF-8 asset in app/src/main/assets/content. Validate it against
[the JSON Schema](content-schema.json) and run `./gradlew testDebugUnitTest`.
Use schemaVersion 1 and increment contentVersion when publishing new content.
The loader rejects unknown keys and validates relationships after decoding.

- Keep topic, subtopic, trick and question IDs unique across the bank. Keep IDs stable
  across revisions because Room history refers to them. Each question names a subtopic
  belonging to its topic. Topics can exist before their exercises are written.
- Give each trick three or four ordered steps and a timedCheckQuestionId from the same
  subtopic. Referenced checks are excluded from the practice pool.
- Use zero-based token indices for highlight and zero-based correctIndex for choices.
  Multiply computes a 64-bit product. Combine joins the supplied pieces verbatim.
- Each question has one payload.type. Keypad answers are decimal strings without
  grouping, exponents or unnecessary leading zeros. Count only digits for maxDigits.
  Match pairs need distinct IDs and unambiguous labels on each side. Step builders
  take two or three ordered blanks. Speed duels use LEFT, RIGHT or EQUAL for the
  larger side or tie. Expressions are display strings. Review arithmetic by hand.
- Provide two shortcut lines and at least one traditional line. Method estimates
  are positive seconds independent of the question countdown and recorded performance.
