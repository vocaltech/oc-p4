const form = document.getElementById('project-form');

form.addEventListener('submit', async (event) => {
  event.preventDefault();
  const payload = /** @type {Record<string, string | File | number>} */ (Object.fromEntries(new FormData(form).entries()));
  payload.budget = Number(payload.budget);

  const response = await fetch('/api/projects', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload)
  });

  if (response.ok) {
    form.reset();
    window.location.href = '/';
  }
});
