    if (!requireAuth()) { /* redirecting */ }

    const I18N = {
      en: {
        logout: 'Logout', workspace: 'Portfolio workspace', workspaceSub: 'Manage your properties, tenants, and contracts in one place.',
        tabHome: 'Overview', tabProperties: 'Properties', tabTenants: 'Tenants', tabContracts: 'Contracts',
        assetsTitle: 'Assets', loading: 'Loading…', selectAsset: 'Select an asset to see details',
        refreshMap: 'Refresh', noAssets: 'No mapped assets yet. Register a property with coordinates.',
        noProperties: 'No properties yet.', noTenants: 'No tenants yet.', noContracts: 'No contracts yet.',
        savedProperty: 'Property saved', savedTenant: 'Tenant saved', savedContract: 'Contract saved'
      },
      sw: {
        logout: 'Toka', workspace: 'Nafasi ya kazi', workspaceSub: 'Simamia mali, wapangaji na mikataba mahali pamoja.',
        tabHome: 'Muhtasari', tabProperties: 'Mali', tabTenants: 'Wapangaji', tabContracts: 'Mikataba',
        assetsTitle: 'Mali', loading: 'Inapakia…', selectAsset: 'Chagua mali kuona maelezo',
        refreshMap: 'Onyesha upya', noAssets: 'Hakuna mali kwenye ramani.', noProperties: 'Hakuna mali bado.',
        noTenants: 'Hakuna wapangaji bado.', noContracts: 'Hakuna mikataba bado.',
        savedProperty: 'Mali imehifadhiwa', savedTenant: 'Mpangaji amehifadhiwa', savedContract: 'Mkataba umehifadhiwa'
      },
      ru: {
        logout: 'Выйти', workspace: 'Рабочее пространство', workspaceSub: 'Управляйте объектами в одном месте.',
        tabHome: 'Обзор', tabProperties: 'Объекты', tabTenants: 'Арендаторы', tabContracts: 'Договоры',
        assetsTitle: 'Активы', loading: 'Загрузка…', selectAsset: 'Выберите объект',
        refreshMap: 'Обновить', noAssets: 'Нет объектов на карте.', noProperties: 'Пока нет объектов.',
        noTenants: 'Пока нет арендаторов.', noContracts: 'Пока нет договоров.',
        savedProperty: 'Объект сохранён', savedTenant: 'Арендатор сохранён', savedContract: 'Договор сохранён'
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
      document.querySelectorAll('.lang-switch button').forEach(b => b.classList.toggle('active', b.dataset.lang === lang));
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
      if (map && map.resize) setTimeout(() => map.resize(), 80);
    }
    applyTheme(localStorage.getItem('mz_theme') || 'light');
    themeToggle.addEventListener('click', () => {
      applyTheme(document.documentElement.getAttribute('data-theme') === 'dark' ? 'light' : 'dark');
    });
    applyI18n();

    function setPageLoading(on) {
      const bar = document.getElementById('pageLoadingBar');
      if (bar) bar.classList.toggle('skeleton-hide', !on);
    }
    function hideMapSkeleton() {
      const sk = document.getElementById('mapSkeleton');
      if (sk) sk.classList.add('is-hidden');
      if (map && map.resize) setTimeout(() => map.resize(), 100);
    }
    function showMapSkeleton() {
      const sk = document.getElementById('mapSkeleton');
      if (sk) sk.classList.remove('is-hidden');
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
        if (btn.dataset.tab === 'home') setTimeout(() => { initMap(); map && map.resize && map.resize(); }, 80);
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
        const active = String(selectedId) === String(p.id) ? ' active' : '';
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
      const m = markersById[id] || markersById[String(id)];
      if (m && map) {
        const ll = m.getLngLat();
        map.flyTo({ center: [ll.lng, ll.lat], zoom: Math.max(map.getZoom(), 14), essential: true });
        m.togglePopup();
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

    let map = null;
    let mapReady = false;
    const mapMarkers = [];
    const DSM = { lat: -6.7924, lng: 39.2083, zoom: 12 };
    let mapboxToken = '';
    let mapboxStyle = 'mapbox://styles/mapbox/streets-v12';

    function clearMapMarkers() {
      mapMarkers.forEach(m => { try { m.remove(); } catch (_) {} });
      mapMarkers.length = 0;
      Object.keys(markersById).forEach(k => delete markersById[k]);
    }

    function buildPopupHtml(p) {
      const loc = [p.street, p.ward, p.district, p.city || p.region].filter(Boolean).join(', ');
      const size = p.size || (p.sizeValue ? `${p.sizeValue} ${p.sizeUnit || 'SQM'}` : '');
      return `
        <div class="mz-map-card">
          <div class="ref">${esc(p.referenceNumber || '')}</div>
          <div class="title">${esc(p.name || 'Property')}</div>
          <div class="meta">${esc(loc || '')}</div>
          ${p.physicalAddress ? `<div class="meta">${esc(p.physicalAddress)}</div>` : ''}
          <div class="row">
            ${p.category ? `<span class="tag">${esc(String(p.category).replace(/_/g,' '))}</span>` : ''}
            ${p.status ? `<span class="tag muted">${esc(p.status)}</span>` : ''}
            ${size ? `<span class="tag muted">${esc(size)}</span>` : ''}
          </div>
        </div>`;
    }

    function plotFeature(lat, lng, p) {
      if (!map || !mapReady) return null;
      if (lat == null || lng == null || Number.isNaN(+lat) || Number.isNaN(+lng)) return null;
      const el = document.createElement('div');
      el.className = 'mz-marker';
      el.title = p.name || 'Property';
      const popup = new mapboxgl.Popup({ offset: 18, maxWidth: '280px' }).setHTML(buildPopupHtml(p));
      const marker = new mapboxgl.Marker({ element: el, anchor: 'bottom' })
        .setLngLat([+lng, +lat])
        .setPopup(popup)
        .addTo(map);
      el.addEventListener('click', () => { if (p.id) selectAsset(p.id); });
      mapMarkers.push(marker);
      if (p.id) markersById[p.id] = marker;
      return marker;
    }

    async function loadMapConfig() {
      try {
        const res = await API.mapConfig();
        const cfg = res.data || res || {};
        mapboxToken = cfg.accessToken || cfg.access_token || '';
        mapboxStyle = cfg.style || mapboxStyle;
        if (cfg.center && cfg.center.lat != null) {
          DSM.lat = +cfg.center.lat;
          DSM.lng = +cfg.center.lng;
        }
        if (cfg.zoom) DSM.zoom = +cfg.zoom;
        return !!(cfg.enabled && mapboxToken);
      } catch (e) {
        console.warn('map-config failed', e);
        return false;
      }
    }

    function showMapMissing(msg) {
      const pane = document.querySelector('.home-map-pane');
      if (!pane) return;
      let box = document.getElementById('mapMissing');
      if (!box) {
        box = document.createElement('div');
        box.id = 'mapMissing';
        box.className = 'mz-map-missing';
        pane.appendChild(box);
      }
      box.innerHTML = msg;
      box.style.display = 'flex';
      hideMapSkeleton();
    }

    function hideMapMissing() {
      const box = document.getElementById('mapMissing');
      if (box) box.style.display = 'none';
    }

    async function initMap() {
      const el = document.getElementById('mapHome');
      if (!el) return;
      if (map) {
        try { map.resize(); } catch (_) {}
        return;
      }
      if (typeof mapboxgl === 'undefined') {
        showMapMissing('Map library failed to load. Check your network and reload.');
        return;
      }
      const ok = await loadMapConfig();
      if (!ok || !mapboxToken) {
        showMapMissing('Mapbox is not configured yet.<br>Set environment variable <code>MAPBOX_ACCESS_TOKEN</code> on Render (public <code>pk.</code> token), then redeploy.');
        return;
      }
      hideMapMissing();
      mapboxgl.accessToken = mapboxToken;
      map = new mapboxgl.Map({
        container: 'mapHome',
        style: mapboxStyle,
        center: [DSM.lng, DSM.lat],
        zoom: DSM.zoom,
        attributionControl: true
      });
      map.addControl(new mapboxgl.NavigationControl({ visualizePitch: false }), 'top-right');
      map.addControl(new mapboxgl.ScaleControl({ maxWidth: 120 }), 'bottom-left');
      map.on('load', () => {
        mapReady = true;
        hideMapSkeleton();
        map.resize();
        loadMapMarkers();
      });
      map.on('error', (e) => {
        console.error('Mapbox error', e);
        if (e && e.error && String(e.error.message || '').toLowerCase().includes('access token')) {
          showMapMissing('Invalid Mapbox token. Check <code>MAPBOX_ACCESS_TOKEN</code> on Render.');
        }
      });
      setTimeout(() => { try { map.resize(); } catch (_) {} }, 200);
    }

    async function loadMapMarkers() {
      if (!map) return;
      showMapSkeleton();
      try {
        if (!mapReady) {
          await new Promise(resolve => {
            if (mapReady) return resolve();
            map.once('load', resolve);
            setTimeout(resolve, 4000);
          });
        }
        clearMapMarkers();
        let plotted = 0;
        try {
          const geo = await API.geojson();
          const feats = (geo && geo.features) || [];
          feats.forEach(f => {
            if (!f.geometry || !f.geometry.coordinates) return;
            const [lng, lat] = f.geometry.coordinates;
            if (plotFeature(lat, lng, f.properties || {})) plotted++;
          });
        } catch (e) { console.warn('geojson failed', e); }

        if (!plotted && lastAssets && lastAssets.length) {
          lastAssets.forEach(p => { if (plotFeature(p.latitude, p.longitude, p)) plotted++; });
        }

        if (!plotted) {
          try {
            const res = await API.listProperties();
            const list = Array.isArray(res) ? res : (Array.isArray(res && res.data) ? res.data : []);
            list.forEach(p => { if (plotFeature(p.latitude, p.longitude, p)) plotted++; });
            const withCoords = list.filter(p => p.latitude != null && p.longitude != null);
            if (list.length) renderAssetOverview(withCoords.length ? withCoords : list);
          } catch (e) { console.warn('property fallback failed', e); }
        }

        if (plotted > 0) {
          const bounds = new mapboxgl.LngLatBounds();
          mapMarkers.forEach(m => bounds.extend(m.getLngLat()));
          if (!bounds.isEmpty()) map.fitBounds(bounds, { padding: 48, maxZoom: 14 });
        } else {
          map.flyTo({ center: [DSM.lng, DSM.lat], zoom: DSM.zoom, essential: true });
        }
        map.resize();
      } catch (err) {
        showAlert(alertEl, err.message, 'error');
        if (map) map.flyTo({ center: [DSM.lng, DSM.lat], zoom: DSM.zoom });
      } finally {
        hideMapSkeleton();
      }
    }
    document.getElementById('reloadMap').onclick = loadMapMarkers;

    (async () => {
      setPageLoading(true);
      showMapSkeleton();
      try {
        const ok = await API.validateSession();
        if (!ok) { location.replace('/login.html'); return; }
        const userNow = API.getUser();
        if (userNow) document.getElementById('userLabel').textContent = userNow.email || userNow.fullName || 'Signed in';
        await initMap();
        const results = await Promise.allSettled([loadProperties(), loadTenants(), loadContracts()]);
        results.forEach(r => {
          if (r.status === 'rejected') {
            console.error(r.reason);
            showAlert(alertEl, (r.reason && r.reason.message) || 'Failed to load some data', 'error');
          }
        });
        await loadMapMarkers();
      } catch (err) {
        showAlert(alertEl, err.message || 'Failed to load workspace', 'error');
        const ao = document.getElementById('assetOverview');
        if (ao) ao.innerHTML = `<p class="empty">${esc(err.message || 'Error')}</p>`;
        try { await initMap(); } catch (_) {}
        hideMapSkeleton();
      } finally {
        setPageLoading(false);
      }
    })();
