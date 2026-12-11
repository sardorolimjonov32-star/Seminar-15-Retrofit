# Seminar 13 – Retrofit: GitHub Users

A Kotlin/JVM Android application built with Jetpack Compose that loads five public GitHub users using Retrofit.

## Requirements

- Android Studio
- JDK 17
- Android SDK 35
- Internet connection
- Android emulator or physical Android device

## Run the project

1. Download or clone this repository.
2. Open the project root folder in Android Studio.
3. Allow Gradle to sync and download dependencies.
4. Run the `app` configuration on an emulator or Android device.
5. Keep the device connected to the internet.

The app requests `https://api.github.com/users?per_page=5`.

## Implemented seminar tasks

1. **Dependencies and permission** – Retrofit 2.9.0, Gson converter 2.9.0, OkHttp logging-interceptor 4.10.0 and `INTERNET` permission.
2. **User model** – Gson maps `avatar_url` to `avatarUrl` with `@SerializedName`. Unused JSON fields are ignored.
3. **GitHubService** – `users()` uses `@GET("users")`; `user()` uses `@GET("users/{login}")` and `@Path`.
4. **Retrofit builder** – base URL includes the required trailing slash and uses `GsonConverterFactory`.
5. **ViewModel and Compose state** – `LaunchedEffect` starts loading; the screen observes `StateFlow` and displays users in a `LazyColumn` keyed by ID.
6. **Query and path** – the list request uses `per_page=5`; tapping a login requests its details.
7. **UiState** – Loading, Success and Error states control the screen.
8. **ApiInstance** – Retrofit is created once with lazy initialization outside the ViewModel.
9. **Logging** – BASIC logging in debug builds and NONE in release builds.
10. **Errors and retry** – network and HTTP errors are represented by `ApiResult`; failed list retries are counted, and after three failed retries the Wi-Fi settings button is shown. A Test 404 button calls a deliberately invalid username.

## Demo video (maximum 40 seconds)

Record your own screen video and replace `demo.mp4` below with the actual filename or a hosted video link. Keep the recording under 40 seconds.

<details>
<summary>Demo video – click to expand</summary>

Add your demo video here, for example:

`[Watch the demo](demo.mp4)`

</details>

### Suggested recording sequence

- **Happy path:** open the app, show the five users, tap one login and show the returned ID and avatar URL.
- **Failure path:** turn on airplane mode, return to the app and use Retry until three attempts fail.
- **Recovery path:** open Wi-Fi settings, restore the connection, return and reload the list.
- **HTTP error:** tap Test 404 and show `Server error: 404`.

## How a request travels from the interface to GitHub

```text
The screen does not make HTTP requests directly. When it opens, LaunchedEffect
calls loadUsers() on the ViewModel. The ViewModel launches a coroutine and calls
the users() function from GitHubService.

Retrofit reads the @GET and @Query annotations and builds the HTTP request.
The OkHttp client sends that request to api.github.com. Its logging interceptor
prints a short request and response summary in debug builds.

GitHub sends JSON back. Retrofit passes the response body to GsonConverterFactory.
Gson converts each JSON object into a User object. The ViewModel receives the
result and updates its StateFlow. Compose observes that state and redraws the
screen with the user list.

If the request fails, safeApiCall turns the exception into an ApiResult error.
The ViewModel updates the UI state so the screen can show an error and the
appropriate retry action.
```

## Important submission checklist

- [ ] Run the app and verify the happy path on a real device or emulator.
- [ ] Test airplane mode, three failed retries, Wi-Fi settings and recovery.
- [ ] Test the 404 button.
- [ ] Record and add the required demo video (maximum 40 seconds).
- [ ] Create a **private repository** in the required TTPU organization.
- [ ] Invite only the teacher as instructed.
- [ ] Check that the README and source files are visible to the teacher.
