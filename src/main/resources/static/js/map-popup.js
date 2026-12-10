/* Shared map popup card HTML for property features */
function mzPropertyPopupHtml(p, esc) {
  const loc = [p.street, p.ward, p.district, p.city || p.region].filter(Boolean).join(', ');
  const addr = p.physicalAddress || '';
  return `
    <div class="mz-map-card">
      <div class="ref">${esc(p.referenceNumber || '')}</div>
      <div class="title">${esc(p.name || 'Property')}</div>
      <div class="meta">${esc(loc || 'Location on file')}</div>
      ${addr ? `<div class="meta">${esc(addr)}</div>` : ''}
      <div class="row">
        ${p.category ? `<span class="tag">${esc(String(p.category).replace(/_/g,' '))}</span>` : ''}
        ${p.status ? `<span class="tag muted">${esc(p.status)}</span>` : ''}
        ${p.size ? `<span class="tag muted">${esc(p.size)}</span>` : ''}
      </div>
    </div>`;
}
