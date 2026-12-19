# Validation — EcoReno

## Architecture

Validation is split into three layers:

1. **Client-side (HTML5)** — `create-project.html`
2. **Client-side (JavaScript)** — `create-project.js`
3. **Server-side (Bean Validation)** — `ProjectPageController` + `ProjectService`

---

## Phase 1 — Page rendering (`ProjectPageController`)

`ProjectPageController.showCreateForm()` (`GET /projects/create`) only delivers the empty form:

```java
@GetMapping("/projects/create")
public String showCreateForm(Model model) {
    model.addAttribute("projectDto", new ProjectDto(null, null, null, "RECEIVED", 0.0, null, null, null));
    return "create-project";
}
```

It does **not** validate user input. The rendered `create-project.html` form is a server-side MVC form with `th:action`, `th:object="${projectDto}"`, and `th:field` bindings. Submission goes to `POST /projects/create` (same controller), handled by `ProjectPageController.createProject()`.

The global `@ModelAttribute addGlobalAttributes()` injects `username`, `roles`, and `role` into every request from the current `Authentication`.

---

## Phase 2 — Client-side HTML5 validation

Fields carry HTML5 constraints for instant feedback:

- `name` — `type="text"` (no `required` attribute)
- `typeRenovation` — `<select>` with `ISOLATION`/`CHAUFFAGE`/`VENTILATION`/`MENUISERIES`/`AUTRE` options (no `required`)
- `budget` — `type="number" step="0.1" min="1"` (no `required`)
- `impact` — `type="text"` (no `required`)
- `description` — `<textarea>` (no `required`)
- `clientId` — `<select>` populated dynamically by JS from `/api/clients` (no `required`)
- `status` — `<select>` pre-selected to `""` ("— Sans changement —"); server defaults to `RECEIVED`

The form carries `novalidate`, so HTML5 constraint checking is disabled by the browser. These attributes are **progressive enhancement / semantic hints only**; they are never trusted as the sole source of truth and are effectively bypassed by `novalidate`.

Error display uses Thymeleaf:
- `th:class="${#fields.hasErrors('name')} ? 'error' : ''"` on each input
- `<span th:if="${#fields.hasErrors('field')}" th:errors="*{field}">` for per-field messages

---

## Phase 3 — Client-side JavaScript submission

`create-project.js` does **not** intercept the form submit. Its only responsibility is loading the client list:

```js
const form = document.getElementById('project-form');
const clientSelect = document.getElementById('clientId');

const loadClients = async () => {
  const response = await fetch('/api/clients');
  const clients = await response.json();
  clients.forEach(client => {
    const option = document.createElement('option');
    option.value = client.id;
    option.text = client.nom;
    clientSelect.appendChild(option);
  });
};

if (document.readyState === 'loading') {
  document.addEventListener('DOMContentLoaded', async () => {
    await loadClients();
  });
} else {
  await loadClients();
}
```

The form submits normally to `POST /projects/create` as `application/x-www-form-urlencoded`; Spring binds it to `ProjectDto` via `@ModelAttribute`.

---

## Phase 4 — Server-side Bean Validation (`ProjectPageController`)

`ProjectPageController.createProject()` (`POST /projects/create`) receives the form data:

```java
@PostMapping("/projects/create")
public String createProject(@Valid @ModelAttribute("projectDto") ProjectDto projectDto,
                            BindingResult result,
                            RedirectAttributes redirectAttributes) {
    if (result.hasErrors()) {
        // Validation failed -> re-display form with Thymeleaf error messages
        return "create-project";
    }

    projectService.create(projectDto);
    redirectAttributes.addFlashAttribute("message", "Projet créé avec succès");
    return "redirect:/";
}
```

`@Valid` triggers Jakarta Bean Validation on `ProjectDto`. Spring performs validation as part of the method invocation setup, **before** your controller method's body executes:

1. Spring instantiates `ProjectDto` and binds the submitted form fields onto it (`name`, `budget`, etc.).
2. Spring runs Jakarta Bean Validation (`@NotBlank`, `@Positive`, etc.) on the populated object.
3. Violations are collected into `BindingResult`.
4. Only then is `createProject()` invoked.

So when the first line of your method body (`if (result.hasErrors())`) runs, `result` already holds all validation errors. Your business logic (`projectService.create()`) only runs when validation passes; otherwise the controller returns `"create-project"` to re-render the form with Thymeleaf per-field error messages.

There is **no** `MethodArgumentNotValidException` / `@RestControllerAdvice` / JSON 400 response path in this flow — that is a separate REST endpoint (`/api/demandes`) not used by this form.

Example constraint on `ProjectDto`:

```java
public record ProjectDto(
        @NotBlank(message = "Le nom du projet est obligatoire")
        String name,
        ...
) {}
```

---

## Phase 5 — Server-side business validation (`ProjectService`)

If Bean Validation passes, `ProjectService.create(projectDto)` runs:

- `clientId` must resolve to an existing `Client` (throws `ResourceNotFoundException` → 404 via `AdviceController.handleNotFound`).
- `employeId` is validated if present; otherwise falls back to the current authenticated employe.
- `status` is parsed; blank/null defaults to `RECEIVED`.

Entity-level constraints on `Project` (`@NotBlank` on `name`/`description`, `@Positive` on `budget`) exist but are primarily enforced at the persistence/database level.

---

## Phase 6 — Error display in the UI

On validation failure, `ProjectPageController` returns `"create-project"` (the same view). Thymeleaf renders per-field errors via `th:errors` and `th:if="${#fields.hasErrors('field')}"`. The input receives the `error` CSS class, and the error message span is displayed with `role="alert"`.

Example rendered behavior for a blank `name`:

```html
<input type="text" id="name" name="name" class="error" />
<span class="error-message" role="alert">Le nom du projet est obligatoire</span>
```

On success, a flash attribute `"Projet créé avec succès"` is set and the browser redirects to `/`.

---

## Summary of data flow

```mermaid
flowchart TD
    A["Open /projects/create"] --> B["GET showCreateForm()"]
    B --> C["Render create-project.html"]
    C --> D["GET /api/clients"]
    D --> E["User fills form & Ajouter"]
    E --> F["POST /projects/create"]
    F --> G["POST createProject()"]
    G --> H{"BindingResult errors?"}
    H -- Yes --> I["Re-render with TH errors"]
    I --> C
    H -- No --> J["projectService.create()"]
    J --> K["Redirect to / + flash message"]
```

### Key principle

`ProjectPageController` handles both rendering and submission in a single server-side MVC controller.<br> 
All real validation happens at `ProjectPageController.createProject()` (`@Valid` + `BindingResult`) and `ProjectService.create()`, with errors reported back through Thymeleaf per-field messages — **not** through a JSON 400 / `@RestControllerAdvice` path.<br>
HTML5 attributes are UX-only (and disabled by `novalidate`); server validation is the source of truth.