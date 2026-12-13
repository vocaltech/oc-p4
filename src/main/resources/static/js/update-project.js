const form = document.getElementById('update-form');
const projectId = form.dataset.projectId;
const employeSelect = document.getElementById('employeSelect');
const hiddenEmployeId = form.querySelector('input[name="employeId"]');

let selectedEmployeId = hiddenEmployeId ? Number(hiddenEmployeId.value) : null;
let loadEmployesPromise = null;

async function loadEmployes() {
  if (!loadEmployesPromise) {
    loadEmployesPromise = (async () => {
      try {
        const response = await fetch('/api/employes', { credentials: 'include' });
        const employes = await response.json();
        if (employeSelect) {
          employeSelect.innerHTML = '';
          employes.forEach((employe) => {
            const option = document.createElement('option');
            option.value = employe.id;
            option.textContent = employe.nom + ' (' + employe.email + ')';
            if (!hiddenEmployeId && selectedEmployeId === null) {
              option.selected = true;
              selectedEmployeId = employe.id;
            }
            employeSelect.appendChild(option);
          });
        }
      } catch (e) {
        console.error('Failed to load employes', e);
      }
    })();
  }
  return loadEmployesPromise;
}

if (employeSelect) {
  loadEmployes();
  employeSelect.addEventListener('change', () => {
    selectedEmployeId = Number(employeSelect.value);
  });
}

form.addEventListener('submit', async (event) => {
  event.preventDefault();
  await loadEmployes();

  // For ADMIN role: track employee ID directly, fallback to first option
  let employeId = hiddenEmployeId ? Number(hiddenEmployeId.value) : selectedEmployeId;
  if (!employeId || employeId <= 0) {
    if (employeSelect && employeSelect.options.length > 0) {
      employeSelect.selectedIndex = 0;
      employeSelect.options[0].selected = true;
      employeId = Number(employeSelect.options[0].value);
    }
  }

  if (!employeId || employeId <= 0) {
    console.error('Aucun employe selectionne');
    return;
  }

  const data = new FormData(form);

  const payload = {
    name: data.get('name'),
    description: data.get('description'),
    typeRenovation: data.get('typeRenovation'),
    status: data.get('status'),
    budget: Number(data.get('budget')),
    impact: data.get('impact'),
    clientId: Number(data.get('clientId')),
    employeId: employeId
  };

  try {
    const csrfResponse = await fetch('/api/csrf-token', { credentials: 'include' });
    const { token, header } = await csrfResponse.json();

    const response = await fetch('/api/demandes/' + projectId, {
      method: 'PUT',
      credentials: 'include',
      headers: {
        'Content-Type': 'application/json',
        [header]: token
      },
      body: JSON.stringify(payload)
    });

    if (response.ok) {
      window.location.href = '/';
    } else {
      console.error('Update failed:', response.status, await response.text());
    }
  } catch (e) {
    console.error('Failed to update project', e);
  }
});
