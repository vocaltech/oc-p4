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
