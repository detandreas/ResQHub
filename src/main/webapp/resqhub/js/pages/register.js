/* register.jsp: Organization Representatives also give their organization's name and address. */
(function () {
  'use strict';

  const role = document.getElementById('role');

  /** Show the organization fields, and require them, only for an organization account. */
  function syncRole() {
    const isHub = role.value === 'hub';
    document.getElementById('organization-fields').hidden = !isHub;
    document.getElementById('organizationName').required = isHub;
    document.getElementById('organizationAddress').required = isHub;
  }

  role.addEventListener('change', syncRole);
  syncRole();
})();
