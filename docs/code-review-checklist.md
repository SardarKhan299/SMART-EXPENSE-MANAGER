# Code Review Checklist

- Architecture boundaries are respected: UI -> ViewModel -> UseCase -> Repository.
- No Android framework types leak into domain models or use cases.
- Room entities and Retrofit DTOs are mapped before entering the domain layer.
- Coroutines are launched from lifecycle-aware scopes.
- UI state is immutable and exposed as `StateFlow`.
- User-entered monetary values are converted to integer minor units.
- Error states are visible to the user and do not crash the screen.
- Unit tests cover validation and ViewModel behavior.
- No secrets, tokens, or production URLs are committed.
