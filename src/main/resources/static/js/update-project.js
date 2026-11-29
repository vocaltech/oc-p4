const form = document.getElementById('update-form');
const projectId = form.dataset.projectId;

form.addEventListener('submit', async (event) => {
  event.preventDefault();
  const payload = /** @type {Record<string, string | File | Number>}*/(Object.fromEntries(new FormData(form).entries()));
  payload.budget = Number(payload.budget);

  const response = await fetch('/api/projects/' + projectId, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload)
  });

  if (response.ok) {
    window.location.href = '/';
  }
});
