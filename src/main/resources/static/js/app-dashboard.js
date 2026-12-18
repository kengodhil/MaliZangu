    if (!requireAuth()) { /* redirecting */ }

    const I18N = {
      en: {
        logout: 'Logout', workspace: 'Portfolio workspace', workspaceSub: 'Manage your properties, tenants, and contracts in one place.',
        tabHome: 'Overview', tabProperties: 'Properties', tabTenants: 'Tenants', tabContracts: 'Contracts',
        assetsTitle: 'Assets', loading: 'Loading…', selectAsset: 'Select an asset to see details',
        refreshMap: 'Refresh', registerProperty: 'Register property', name: 'Name *', category: 'Category *',
        description: 'Description', locationHierarchy: 'Location hierarchy', city: 'City', region: 'Region',
        district: 'District', ward: 'Ward', street: 'Street', road: 'Road', physicalAddress: 'Physical address',
        latitude: 'Latitude', longitude: 'Longitude', measurement: 'Measurement', sizeValue: 'Size value',
        sizeUnit: 'Size unit', media: 'Media', pictures: 'Pictures', video: 'Video', saveProperty: 'Save property',
        yourProperties: 'Your properties', addTenant: 'Add tenant', fullName: 'Full name *', email: 'Email',
        phone: 'Phone', idType: 'ID type', idNumber: 'ID number', emergencyContact: 'Emergency contact',
        address: 'Address', notes: 'Notes', saveTenant: 'Save tenant', tenants: 'Tenants',
        newContract: 'New contract', tenant: 'Tenant *', property: 'Property *', startDate: 'Start date *',
        endDate: 'End date', monthlyRent: 'Monthly rent (TZS) *', deposit: 'Security deposit',
        terms: 'Terms summary', signedDoc: 'Signed document', saveContract: 'Save contract', contracts: 'Contracts',
        noAssets: 'No mapped assets yet. Register a property with coordinates.',
        noProperties: 'No properties yet. Register one on the left.', noTenants: 'No tenants yet.',
        noContracts: 'No contracts yet.', savedProperty: 'Property saved', savedTenant: 'Tenant saved',
        savedContract: 'Contract saved'
      },
      sw: {
        logout: 'Toka', workspace: 'Nafasi ya kazi', workspaceSub: 'Simamia mali, wapangaji na mikataba mahali pamoja.',
        tabHome: 'Muhtasari', tabProperties: 'Mali', tabTenants: 'Wapangaji', tabContracts: 'Mikataba',
        assetsTitle: 'Mali', loading: 'Inapakia…', selectAsset: 'Chagua mali kuona maelezo',
        refreshMap: 'Onyesha upya', registerProperty: 'Sajili mali', name: 'Jina *', category: 'Aina *',
        description: 'Maelezo', locationHierarchy: 'Mahali', city: 'Jiji', region: 'Mkoa',
        district: 'Wilaya', ward: 'Kata', street: 'Mtaa', road: 'Barabara', physicalAddress: 'Anwani',
        latitude: 'Latitudo', longitude: 'Longitudo', measurement: 'Kipimo', sizeValue: 'Ukubwa',
        sizeUnit: 'Kipimo cha ukubwa', media: 'Picha na video', pictures: 'Picha', video: 'Video',
        saveProperty: 'Hifadhi mali', yourProperties: 'Mali zako', addTenant: 'Ongeza mpangaji',
        fullName: 'Jina kamili *', email: 'Barua pepe', phone: 'Simu', idType: 'Aina ya kitambulisho',
        idNumber: 'Namba ya kitambulisho', emergencyContact: 'Mawasiliano ya dharura',
        address: 'Anwani', notes: 'Maelezo', saveTenant: 'Hifadhi mpangaji', tenants: 'Wapangaji',
        newContract: 'Mkataba mpya', tenant: 'Mpangaji *', property: 'Mali *', startDate: 'Tarehe ya kuanza *',
        endDate: 'Tarehe ya mwisho', monthlyRent: 'Kodi ya mwezi (TZS) *', deposit: 'Amana',
        terms: 'Muhtasari wa masharti', signedDoc: 'Hati iliyotiwa saini', saveContract: 'Hifadhi mkataba',
        contracts: 'Mikataba', noAssets: 'Hakuna mali kwenye ramani. Sajili mali na kuratibu.',
        noProperties: 'Hakuna mali bado.', noTenants: 'Hakuna wapangaji bado.',
        noContracts: 'Hakuna mikataba bado.', savedProperty: 'Mali imehifadhiwa', savedTenant: 'Mpangaji amehifadhiwa',
        savedContract: 'Mkataba umehifadhiwa'
      },
      ru: {
        logout: 'Выйти', workspace: 'Рабочее пространство', workspaceSub: 'Управляйте объектами, арендаторами и договорами в одном месте.',
        tabHome: 'Обзор', tabProperties: 'Объекты', tabTenants: 'Арендаторы', tabContracts: 'Договоры',
        assetsTitle: 'Активы', loading: 'Загрузка…', selectAsset: 'Выберите объект для подробностей',
        refreshMap: 'Обновить', registerProperty: 'Добавить объект', name: 'Название *', category: 'Категория *',
        description: 'Описание', locationHierarchy: 'Адрес', city: 'Город', region: 'Регион',
        district: 'Район', ward: 'Квартал', street: 'Улица', road: 'Дорога', physicalAddress: 'Адрес',
        latitude: 'Широта', longitude: 'Долгота', measurement: 'Площадь', sizeValue: 'Размер',
        sizeUnit: 'Единица', media: 'Медиа', pictures: 'Фото', video: 'Видео',
        saveProperty: 'Сохранить объект', yourProperties: 'Ваши объекты', addTenant: 'Добавить арендатора',
        fullName: 'ФИО *', email: 'Email', phone: 'Телефон', idType: 'Тип документа',
        idNumber: 'Номер документа', emergencyContact: 'Экстренный контакт',
        address: 'Адрес', notes: 'Заметки', saveTenant: 'Сохранить арендатора', tenants: 'Арендаторы',
        newContract: 'Новый договор', tenant: 'Арендатор *', property: 'Объект *', startDate: 'Начало *',
        endDate: 'Окончание', monthlyRent: 'Аренда в месяц (TZS) *', deposit: 'Залог',
        terms: 'Условия', signedDoc: 'Подписанный документ', saveContract: 'Сохранить договор',
        contracts: 'Договоры', noAssets: 'Нет объектов на карте. Добавьте объект с координатами.',
        noProperties: 'Пока нет объектов.', noTenants: 'Пока нет арендаторов.',
        noContracts: 'Пока нет договоров.', savedProperty: 'Объект сохранён', savedTenant: 'Арендатор сохранён',
        savedContract: 'Договор сохранён'
      }
    };

    let lang = localStorage.getItem('mz_lang') || 'en';
    function t(key) { return (I18N[lang] && I18N[lang][key]) || I18N.en[key] || key; }
    function applyI18n() {
      document.documentElement.lang = lang === 'sw' ? 'sw' : (lang === 'ru' ? 'ru' : 'en');
      document.querySelectorAll('[data-i18n]').forEach(el => {
        const k = el.getAttribute('data-i18n');
        if (k && t(k)) el.textContent = t(k);
      });
      document.querySelectorAll('.lang-switch button').forEach(b => {
        b.classList.toggle('active', b.dataset.lang === lang);
      });
    }
    document.querySelectorAll('.lang-switch button').forEach(btn => {
      btn.addEventListener('click', () => {
        lang = btn.dataset.lang;
        localStorage.setItem('mz_lang', lang);
        applyI18n();
        renderAssetOverview(lastAssets);
      });
    });

    const themeToggle = document.getElementById('themeToggle');
    function applyTheme(theme) {
      document.documentElement.setAttribute('data-theme', theme);
      localStorage.setItem('mz_theme', theme);
      themeToggle.textContent = theme === 'dark' ? '☀' : '◐';
      themeToggle.title = theme === 'dark' ? 'Light' : 'Dark';
      if (map && window.L) setTimeout(() => map.invalidateSize(), 80);
    }
    applyTheme(localStorage.getItem('mz_theme') || 'light');
    themeToggle.addEventListener('click', () => {
      const next = document.documentElement.getAttribute('data-theme') === 'dark' ? 'light' : 'dark';
      applyTheme(next);
    });

    applyI18n();

    function setPageLoading(on) {
      const bar = document.getElementById('pageLoadingBar');
      if (bar) bar.classList.toggle('skeleton-hide', !on);
    }
    function hideMapSkeleton() {
      const sk = document.getElementById('mapSkeleton');
      const mapEl = document.getElementById('mapHome');
      if (sk) sk.classList.add('skeleton-hide');
      if (mapEl) mapEl.classList.remove('skeleton-hide');
      if (map) setTimeout(() => map.invalidateSize(), 80);
    }
    function showListSkeleton(containerId, rows = 3) {
      const el = document.getElementById(containerId);
      if (!el) return;
      const cards = Array.from({ length: rows }, () =>
        `<div class="skeleton-card"><div class="skeleton skeleton-title"></div><div class="skeleton skeleton-text"></div><div class="skeleton skeleton-text sm"></div></div>`
      ).join('');
      el.innerHTML = `<div class="skeleton-list" data-skeleton>${cards}</div>`;
    }

    const alertEl = document.getElementById('alert');
    const user = API.getUser();
    document.getElementById('userLabel').textContent = user?.email || user?.fullName || 'Signed in';
    document.getElementById('logoutBtn').onclick = () => { API.clearAuth(); location.replace('/login.html'); };

    document.querySelectorAll('.tab').forEach(btn => {
      btn.addEventListener('click', () => {
        document.querySelectorAll('.tab').forEach(b => b.classList.remove('active'));
        document.querySelectorAll('.panel').forEach(p => p.classList.remove('active'));
        btn.classList.add('active');
        document.getElementById('panel-' + btn.dataset.tab).classList.add('active');
        if (btn.dataset.tab === 'home') setTimeout(() => { initMap(); map && map.invalidateSize(); }, 60);
      });
    });

    function esc(s) {
      return String(s ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
    }

    let lastAssets = [];
    let selectedId = null;
    const markersById = {};

    function renderAssetOverview(list) {
      lastAssets = list || [];
      const el = document.getElementById('assetOverview');
      document.getElementById('assetCount').textContent = String(lastAssets.length);
      if (!lastAssets.length) {
        el.innerHTML = `<p class="empty">${esc(t('noAssets'))}</p>`;
        return;
      }
      el.innerHTML = lastAssets.map(p => {
        const loc = [p.ward, p.district, p.city || p.region].filter(Boolean).join(', ');
        const size = p.sizeValue ? `${p.sizeValue} ${p.sizeUnit || 'SQM'}` : '';
        const active = selectedId === p.id ? ' active' : '';
        return `<button type="button" class="asset-item${active}" data-id="${esc(p.id)}">
          <div class="ref">${esc(p.referenceNumber || '')}</div>
          <div class="name">${esc(p.name || '')}</div>
          <div class="loc">${esc(loc || '—')}</div>
          <div class="tags">
            ${p.category ? `<span class="chip">${esc(String(p.category).replace(/_/g,' '))}</span>` : ''}
            ${size ? `<span class="chip">${esc(size)}</span>` : ''}
          </div>
        </button>`;
      }).join('');
      el.querySelectorAll('.asset-item').forEach(btn => {
        btn.addEventListener('click', () => selectAsset(btn.dataset.id));
      });
    }

    function selectAsset(id) {
      selectedId = id;
      const p = lastAssets.find(x => String(x.id) === String(id));
      document.querySelectorAll('.asset-item').forEach(b => b.classList.toggle('active', b.dataset.id === String(id)));
      const strip = document.getElementById('selectedDetail');
      if (!p) {
        strip.innerHTML = `<span>${esc(t('selectAsset'))}</span>`;
        return;
      }
      const loc = [p.street, p.ward, p.district, p.city || p.region].filter(Boolean).join(', ');
      const size = p.sizeValue ? `${p.sizeValue} ${p.sizeUnit || 'SQM'}` : '—';
      strip.innerHTML = `<strong>${esc(p.name)}</strong> · ${esc(p.referenceNumber || '')}<br>${esc(loc || '—')} · ${esc(size)} · ${esc(p.status || '')}`;
      const m = markersById[id];
      if (m && map) {
        map.setView(m.getLatLng(), Math.max(map.getZoom(), 14));
        m.openPopup();
      }
    }

    async function loadProperties() {
      const res = await API.listProperties();
      const list = Array.isArray(res) ? res : (Array.isArray(res && res.data) ? res.data : []);
      const el = document.getElementById('propertyList');
      const sel = document.getElementById('contractProperty');
      sel.innerHTML = '<option value="">—</option>';
      if (!list.length) {
        el.innerHTML = `<p class="empty">${esc(t('noProperties'))}</p>`;
      } else {
        el.innerHTML = '<div class="table-wrap"><table><thead><tr><th>Ref</th><th>Name</th><th>Location</th><th>Size</th></tr></thead><tbody>' +
          list.map(p => {
            sel.innerHTML += `<option value="${esc(p.id)}">${esc(p.name)} (${esc(p.referenceNumber)})</option>`;
            const loc = [p.ward, p.district, p.city || p.region].filter(Boolean).join(', ');
            const size = p.sizeValue ? `${p.sizeValue} ${p.sizeUnit || 'SQM'}` : '—';
            return `<tr><td><span class="chip">${esc(p.referenceNumber)}</span></td><td><strong>${esc(p.name)}</strong><br><span class="muted">${esc(p.category)}</span></td><td>${esc(loc) || '—'}</td><td>${esc(size)}</td></tr>`;
          }).join('') + '</tbody></table></div>';
      }
      const withCoords = list.filter(p => p.latitude != null && p.longitude != null);
      renderAssetOverview(withCoords.length ? withCoords : list);
    }

    async function loadTenants() {
      const res = await API.listTenants();
      const list = Array.isArray(res) ? res : (Array.isArray(res && res.data) ? res.data : []);
      const el = document.getElementById('tenantList');
      const sel = document.getElementById('contractTenant');
      sel.innerHTML = '<option value="">—</option>';
      if (!list.length) {
        el.innerHTML = `<p class="empty">${esc(t('noTenants'))}</p>`;
        return;
      }
      el.innerHTML = '<div class="table-wrap"><table><thead><tr><th>Name</th><th>Contact</th><th>City</th></tr></thead><tbody>' +
        list.map(tn => {
          sel.innerHTML += `<option value="${esc(tn.id)}">${esc(tn.fullName)}</option>`;
          return `<tr><td><strong>${esc(tn.fullName)}</strong></td><td>${esc(tn.phone || tn.email || '—')}</td><td>${esc(tn.city || '—')}</td></tr>`;
        }).join('') + '</tbody></table></div>';
    }

    async function loadContracts() {
      const res = await API.listContracts();
      const list = Array.isArray(res) ? res : (Array.isArray(res && res.data) ? res.data : []);
      const el = document.getElementById('contractList');
      if (!list.length) {
        el.innerHTML = `<p class="empty">${esc(t('noContracts'))}</p>`;
        return;
      }
      el.innerHTML = '<div class="table-wrap"><table><thead><tr><th>Period</th><th>Rent</th><th>Status</th><th>Doc</th></tr></thead><tbody>' +
        list.map(c => {
          const doc = c.documentUrl ? `<a href="${esc(c.documentUrl)}" target="_blank" rel="noopener">View</a>` : '—';
          return `<tr><td>${esc(c.startDate)} → ${esc(c.endDate || 'open')}</td><td>${esc(c.monthlyRent)} ${esc(c.currency || 'TZS')}</td><td><span class="chip">${esc(c.status || 'ACTIVE')}</span></td><td>${doc}</td></tr>`;
        }).join('') + '</tbody></table></div>';
    }

    document.getElementById('propertyForm').addEventListener('submit', async (e) => {
      e.preventDefault();
      const fd = new FormData(e.target);
      const body = {
        name: fd.get('name'), category: fd.get('category'),
        description: fd.get('description') || null,
        city: fd.get('city') || null, region: fd.get('region') || null,
        district: fd.get('district') || null, ward: fd.get('ward') || null,
        street: fd.get('street') || null, road: fd.get('road') || null,
        physicalAddress: fd.get('physicalAddress') || null,
        latitude: fd.get('latitude') ? Number(fd.get('latitude')) : null,
        longitude: fd.get('longitude') ? Number(fd.get('longitude')) : null,
        sizeValue: fd.get('sizeValue') ? Number(fd.get('sizeValue')) : null,
        sizeUnit: fd.get('sizeUnit') || 'SQM'
      };
      try {
        const res = await API.createProperty(body);
        const id = res.data?.id || res.id;
        const images = document.getElementById('propImages').files;
        for (const f of images) await API.uploadPropertyMedia(id, f, 'image');
        const video = document.getElementById('propVideo').files[0];
        if (video) await API.uploadPropertyMedia(id, video, 'video');
        showAlert(alertEl, t('savedProperty') + (images.length || video ? ' + media' : ''), 'ok');
        e.target.reset();
        await loadProperties();
        await loadMapMarkers();
      } catch (err) { showAlert(alertEl, err.message, 'error'); }
    });

    document.getElementById('tenantForm').addEventListener('submit', async (e) => {
      e.preventDefault();
      const fd = new FormData(e.target);
      const body = Object.fromEntries(fd.entries());
      Object.keys(body).forEach(k => { if (body[k] === '') body[k] = null; });
      try {
        await API.createTenant(body);
        showAlert(alertEl, t('savedTenant'), 'ok');
        e.target.reset();
        await loadTenants();
      } catch (err) { showAlert(alertEl, err.message, 'error'); }
    });

    document.getElementById('contractForm').addEventListener('submit', async (e) => {
      e.preventDefault();
      const fd = new FormData(e.target);
      const body = {
        tenantId: fd.get('tenantId'), propertyId: fd.get('propertyId'),
        startDate: fd.get('startDate'), endDate: fd.get('endDate') || null,
        monthlyRent: Number(fd.get('monthlyRent')),
        securityDeposit: fd.get('securityDeposit') ? Number(fd.get('securityDeposit')) : null,
        termsSummary: fd.get('termsSummary') || null, currency: 'TZS'
      };
      try {
        const res = await API.createContract(body);
        const file = document.getElementById('contractFile').files[0];
        if (file) await API.uploadContractDoc(res.data?.id || res.id, file);
        showAlert(alertEl, t('savedContract') + (file ? ' + doc' : ''), 'ok');
        e.target.reset();
        await loadContracts();
      } catch (err) { showAlert(alertEl, err.message, 'error'); }
    });

    let map, layer;
    function initMap() {
      hideMapSkeleton();
      if (!map) {
        map = L.map('mapHome').setView([-6.369, 34.888], 6);
        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
          attribution: '&copy; OpenStreetMap'
        }).addTo(map);
        layer = L.layerGroup().addTo(map);
      }
      setTimeout(() => map.invalidateSize(), 120);
      loadMapMarkers();
    }

    async function loadMapMarkers() {
      if (!layer) return;
      try {
        const geo = await API.geojson();
        layer.clearLayers();
        Object.keys(markersById).forEach(k => delete markersById[k]);
        const feats = (geo.features || geo.data?.features || []);
        feats.forEach(f => {
          if (!f.geometry?.coordinates) return;
          const [lng, lat] = f.geometry.coordinates;
          const p = f.properties || {};
          const loc = [p.street, p.ward, p.district, p.city || p.region].filter(Boolean).join(', ');
          const html = `
            <div class="mz-map-card">
              <div class="ref">${esc(p.referenceNumber || '')}</div>
              <div class="title">${esc(p.name || 'Property')}</div>
              <div class="meta">${esc(loc || '')}</div>
              ${p.physicalAddress ? `<div class="meta">${esc(p.physicalAddress)}</div>` : ''}
              <div class="row">
                ${p.category ? `<span class="tag">${esc(String(p.category).replace(/_/g,' '))}</span>` : ''}
                ${p.status ? `<span class="tag muted">${esc(p.status)}</span>` : ''}
                ${p.size ? `<span class="tag muted">${esc(p.size)}</span>` : ''}
              </div>
            </div>`;
          const marker = L.marker([lat, lng]).addTo(layer).bindPopup(html, { maxWidth: 280 });
          marker.on('click', () => selectAsset(p.id));
          if (p.id) markersById[p.id] = marker;
        });
        if (feats.length) {
          const b = L.featureGroup(layer.getLayers()).getBounds();
          if (b.isValid()) map.fitBounds(b.pad(0.2));
        }
      } catch (err) { showAlert(alertEl, err.message, 'error'); }
    }
    document.getElementById('reloadMap').onclick = loadMapMarkers;

    (async () => {
      setPageLoading(true);
      try {
        const ok = await API.validateSession();
        if (!ok) {
          location.replace('/login.html');
          return;
        }
        const userNow = API.getUser();
        if (userNow) {
          document.getElementById('userLabel').textContent = userNow.email || userNow.fullName || 'Signed in';
        }
        const results = await Promise.allSettled([
          loadProperties(),
          loadTenants(),
          loadContracts()
        ]);
        results.forEach(r => {
          if (r.status === 'rejected') {
            console.error(r.reason);
            showAlert(alertEl, (r.reason && r.reason.message) || 'Failed to load some data', 'error');
          }
        });
        initMap();
      } catch (err) {
        showAlert(alertEl, err.message || 'Failed to load workspace', 'error');
        const ao = document.getElementById('assetOverview');
        if (ao) ao.innerHTML = `<p class="empty">${esc(err.message || 'Error')}</p>`;
        hideMapSkeleton();
      } finally {
        setPageLoading(false);
      }
    })();
