/*
 * ShopLab – application de démonstration pour la formation Selenium.
 *
 * Tout est simulé dans le navigateur (aucun backend) : les données sont stockées dans
 * sessionStorage / localStorage et chaque « appel serveur » est remplacé par un délai
 * ALÉATOIRE. C'est voulu : les tests doivent synchroniser sur l'état de la page,
 * jamais sur une durée fixe.
 *
 * Réglage de la latence : ajoutez ?latency=3000 à n'importe quelle URL (0 = instantané).
 * Utilisateur « bob.lent » : toutes les latences sont multipliées par 3.
 *
 * Points d'accroche pour les tests (contrat avec les développeurs) :
 *   #product-list[data-state]    "loading" | "ready"
 *   #product-list[data-query]    terme de recherche des résultats AFFICHÉS
 *   #product-list[data-category] catégorie des résultats affichés
 *   #product-list[data-sort]     tri des résultats affichés
 *   #cart-badge[data-count]      nombre d'articles dans le panier
 *   [data-cents]                 montants en centimes (évite de parser "1 234,56 €")
 *   #cart-items[data-state]      "ready" | "updating"
 *   #promo-message[data-status]  "pending" | "success" | "error"
 *   #orders[data-state]          "loading" | "ready"
 */
(function () {
  'use strict';

  // ------------------------------------------------------------------ Données
  const USERS = {
    'alice':          { password: 'Selenium2026!', name: 'Alice Martin',   speed: 1 },
    'bob.lent':       { password: 'Selenium2026!', name: 'Bob Lenoir',     speed: 3 },
    'charlie.bloque': { password: 'Selenium2026!', name: 'Charlie Dupont', speed: 1, locked: true },
  };

  const CATEGORIES = { bureau: 'Bureau', audio: 'Audio', livres: 'Livres', lifestyle: 'Lifestyle' };

  const PRODUCTS = [
    { id: 'p01', name: 'Clavier mécanique',           category: 'bureau',    priceCents: 8990,  stock: 12, icon: '⌨️', desc: 'Switches silencieux, rétroéclairage blanc.' },
    { id: 'p02', name: 'Souris ergonomique',          category: 'bureau',    priceCents: 3990,  stock: 30, icon: '🖱️', desc: 'Prise verticale, adieu les douleurs au poignet.' },
    { id: 'p03', name: 'Écran 27 pouces',             category: 'bureau',    priceCents: 24900, stock: 4,  icon: '🖥️', desc: 'Dalle QHD 75 Hz, idéale pour lire des logs.' },
    { id: 'p04', name: 'Casque audio sans fil',       category: 'audio',     priceCents: 12900, stock: 8,  icon: '🎧', desc: 'Réduction de bruit active, 30 h d\'autonomie.' },
    { id: 'p05', name: 'Enceinte Bluetooth',          category: 'audio',     priceCents: 5990,  stock: 15, icon: '🔊', desc: 'Pour fêter chaque build vert.' },
    { id: 'p06', name: 'Livre Selenium en pratique',  category: 'livres',    priceCents: 3450,  stock: 20, icon: '📘', desc: 'Locators, attentes et Page Objects.' },
    { id: 'p07', name: 'Livre Tests E2E sans stress', category: 'livres',    priceCents: 2900,  stock: 20, icon: '📗', desc: 'Écrire des tests robustes et lisibles.' },
    { id: 'p08', name: 'Mug du testeur',              category: 'lifestyle', priceCents: 1490,  stock: 50, icon: '☕', desc: '« Ça marche sur ma machine. »' },
    { id: 'p09', name: 'Sweat Green Build',           category: 'lifestyle', priceCents: 4490,  stock: 10, icon: '🧥', desc: 'Coton bio, vert comme une pipeline qui passe.' },
    { id: 'p10', name: 'Plante anti-stress',          category: 'lifestyle', priceCents: 1990,  stock: 25, icon: '🪴', desc: 'Résiste aux tests instables.' },
    { id: 'p11', name: 'Webcam HD',                   category: 'bureau',    priceCents: 4990,  stock: 7,  icon: '📷', desc: '1080p, parfaite pour les démos du vendredi.' },
    { id: 'p12', name: 'Lampe de bureau LED',         category: 'bureau',    priceCents: 6400,  stock: 0,  icon: '💡', desc: 'Lumière chaude réglable. Bientôt de retour.' },
  ];

  const PAGE_SIZE = 8;
  const MAX_QTY = 5;
  const FREE_SHIPPING_CENTS = 5000;
  const SHIPPING_CENTS = 490;
  const PROMOS = { SELENIUM10: 0.10 };
  const DECLINED_CARD = '4000000000000002';
  const REQUIRED = 'Ce champ est obligatoire.';

  // ------------------------------------------------------------------ Utilitaires
  const $ = (selector, root = document) => root.querySelector(selector);
  const params = new URLSearchParams(location.search);

  if (params.has('latency')) {
    const value = parseInt(params.get('latency'), 10);
    if (!Number.isNaN(value) && value >= 0) localStorage.setItem('shoplab.latency', String(value));
  }

  function baseLatency() {
    const value = parseInt(localStorage.getItem('shoplab.latency') ?? '1000', 10);
    return Number.isNaN(value) ? 1000 : value;
  }

  function speedOf(username) { return (USERS[username] && USERS[username].speed) || 1; }

  /** Simule un appel réseau : durée aléatoire entre 60 % et 140 % de la latence. */
  function delay(factor) {
    const ms = baseLatency() * factor * speedOf(currentUser()) * (0.6 + Math.random() * 0.8);
    return new Promise(resolve => setTimeout(resolve, Math.round(ms)));
  }

  function formatCents(cents) {
    return (cents / 100).toFixed(2).replace('.', ',') + ' €';
  }

  function normalize(text) {
    return text.normalize('NFD').replace(/[̀-ͯ]/g, '').toLowerCase().trim();
  }

  function plural(n, singular, pluralForm) { return n + ' ' + (n > 1 ? pluralForm : singular); }

  function product(id) { return PRODUCTS.find(p => p.id === id); }

  function escapeHtml(text) {
    return String(text).replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', '\'': '&#39;' }[c]));
  }

  // ------------------------------------------------------------------ Session & stockage
  function currentUser() { return sessionStorage.getItem('shoplab.session'); }

  function requireAuth() {
    const user = currentUser();
    if (!user || !USERS[user]) {
      location.replace('login.html?reason=auth');
      return false;
    }
    return true;
  }

  function readJson(key, fallback) {
    try { return JSON.parse(localStorage.getItem(key)) ?? fallback; } catch (e) { return fallback; }
  }

  function getCart() { return readJson('shoplab.cart.' + currentUser(), []); }
  function saveCart(cart) { localStorage.setItem('shoplab.cart.' + currentUser(), JSON.stringify(cart)); }
  function cartCount() { return getCart().reduce((sum, line) => sum + line.qty, 0); }

  function getOrders() { return readJson('shoplab.orders.' + currentUser(), []); }
  function saveOrders(orders) { localStorage.setItem('shoplab.orders.' + currentUser(), JSON.stringify(orders)); }

  function getPromo() { return sessionStorage.getItem('shoplab.promo'); }

  function computeTotals(cart, promoCode) {
    const subtotal = cart.reduce((sum, line) => sum + product(line.id).priceCents * line.qty, 0);
    const rate = PROMOS[promoCode] || 0;
    const discount = Math.round(subtotal * rate);
    const afterDiscount = subtotal - discount;
    const shipping = subtotal === 0 || afterDiscount >= FREE_SHIPPING_CENTS ? 0 : SHIPPING_CENTS;
    const items = cart.reduce((sum, line) => sum + line.qty, 0);
    return { subtotal, discount, shipping, total: afterDiscount + shipping, items };
  }

  function setAmount(element, cents, text) {
    element.dataset.cents = String(cents);
    element.textContent = text ?? formatCents(cents);
  }

  // ------------------------------------------------------------------ Mise en page commune
  function renderHeader(active) {
    const user = USERS[currentUser()];
    const header = document.createElement('header');
    header.className = 'topbar';
    header.innerHTML = `
      <div class="topbar-inner">
        <a class="brand" href="catalogue.html">Shop<span>Lab</span></a>
        <nav class="nav" aria-label="Navigation principale">
          <a id="nav-catalogue" href="catalogue.html" class="${active === 'catalogue' ? 'active' : ''}">Catalogue</a>
          <a id="orders-link" href="commandes.html" class="${active === 'commandes' ? 'active' : ''}">Mes commandes</a>
          <a id="cart-link" href="panier.html" class="${active === 'panier' ? 'active' : ''}">Panier<span id="cart-badge" class="badge" data-count="0">0</span></a>
        </nav>
        <div class="user">
          <span>Connecté·e : <strong id="user-name">${escapeHtml(user.name)}</strong></span>
          <a id="logout-link" href="login.html?logout=1">Déconnexion</a>
        </div>
      </div>`;
    document.body.prepend(header);
    updateBadge();
  }

  function updateBadge() {
    const badge = document.getElementById('cart-badge');
    if (!badge) return;
    const count = cartCount();
    badge.textContent = String(count);
    badge.dataset.count = String(count);
    badge.hidden = count === 0;
  }

  function renderFooter() {
    const footer = document.createElement('footer');
    footer.className = 'footer';
    const user = currentUser();
    const factor = speedOf(user);
    footer.innerHTML = `ShopLab · application de démonstration pour la formation Selenium ·
      latence simulée ≈ <span id="latency-info">${baseLatency()}</span> ms${factor > 1 ? ' (× ' + factor + ' pour cet utilisateur)' : ''}
      · modifiable avec <code>?latency=3000</code>`;
    document.body.appendChild(footer);
  }

  function toast(message, type = 'success') {
    let container = document.getElementById('toast-container');
    if (!container) {
      container = document.createElement('div');
      container.id = 'toast-container';
      container.setAttribute('aria-live', 'polite');
      document.body.appendChild(container);
    }
    const element = document.createElement('div');
    element.className = 'toast ' + type;
    element.setAttribute('role', 'status');
    element.textContent = message;
    container.appendChild(element);
    setTimeout(() => element.classList.add('leaving'), 2600);
    setTimeout(() => element.remove(), 3000);
  }

  // ------------------------------------------------------------------ Page : connexion
  function initLogin() {
    const form = $('#login-form');
    const username = $('#username');
    const password = $('#password');
    const error = $('#login-error');
    const info = $('#login-info');

    function showInfo(message) { info.textContent = message; info.hidden = false; }
    function showError(message) { error.textContent = message; error.hidden = false; }

    if (params.get('logout') === '1') {
      sessionStorage.removeItem('shoplab.session');
      sessionStorage.removeItem('shoplab.promo');
      showInfo('Vous avez été déconnecté.');
    } else if (params.get('reason') === 'auth') {
      showInfo('Veuillez vous connecter pour accéder à cette page.');
    }

    form.addEventListener('submit', event => {
      event.preventDefault();
      error.hidden = true;
      const login = username.value.trim();
      const pwd = password.value;
      if (!login) return showError('L\'identifiant est obligatoire.');
      if (!pwd) return showError('Le mot de passe est obligatoire.');
      const user = USERS[login];
      if (!user || user.password !== pwd) return showError('Identifiant ou mot de passe incorrect.');
      if (user.locked) return showError('Ce compte est verrouillé. Contactez le support.');
      sessionStorage.setItem('shoplab.session', login);
      location.href = 'catalogue.html';
    });
  }

  // ------------------------------------------------------------------ Page : catalogue
  function productCard(p) {
    const card = document.createElement('article');
    card.className = 'product-card' + (p.stock === 0 ? ' out-of-stock' : '');
    card.dataset.productId = p.id;
    card.dataset.priceCents = String(p.priceCents);
    card.dataset.category = p.category;
    const button = p.stock === 0
      ? `<button class="add-to-cart" type="button" data-testid="add-to-cart-${p.id}" disabled>Rupture de stock</button>`
      : `<button class="add-to-cart" type="button" data-testid="add-to-cart-${p.id}">Ajouter au panier</button>`;
    card.innerHTML = `
      <div class="product-visual" aria-hidden="true">${p.icon}</div>
      <span class="product-category">${CATEGORIES[p.category]}</span>
      <h3 class="product-name">${escapeHtml(p.name)}</h3>
      <p class="product-desc">${escapeHtml(p.desc)}</p>
      ${p.stock === 0 ? '<span class="stock-badge">Rupture de stock</span>' : ''}
      <div class="product-footer">
        <span class="product-price">${formatCents(p.priceCents)}</span>
        ${button}
      </div>`;
    return card;
  }

  function initCatalogue() {
    if (!requireAuth()) return;
    renderHeader('catalogue');
    renderFooter();

    const list = $('#product-list');
    const loader = $('#loader');
    const count = $('#results-count');
    const noResult = $('#no-result');
    const loadMore = $('#load-more');
    const search = $('#search');
    const category = $('#category');
    const sort = $('#sort');

    const state = { query: '', category: 'all', sort: 'relevance', expanded: false, results: [], token: 0 };

    function setLoading(loading) {
      loader.hidden = !loading;
      list.setAttribute('aria-busy', String(loading));
      list.dataset.state = loading ? 'loading' : 'ready';
    }

    function matching() {
      const q = normalize(state.query);
      return PRODUCTS.filter(p =>
        (state.category === 'all' || p.category === state.category) &&
        (!q || normalize(p.name).includes(q)));
    }

    function sorted(products) {
      const copy = products.slice();
      if (state.sort === 'price-asc') copy.sort((a, b) => a.priceCents - b.priceCents);
      if (state.sort === 'price-desc') copy.sort((a, b) => b.priceCents - a.priceCents);
      if (state.sort === 'name-asc') copy.sort((a, b) => a.name.localeCompare(b.name, 'fr'));
      return copy;
    }

    function isPaginated() { return !state.query && state.category === 'all' && !state.expanded; }

    // Reconstruit TOUTE la liste : les anciennes références WebElement deviennent « stale ».
    function render() {
      const all = sorted(state.results);
      const visible = isPaginated() ? all.slice(0, PAGE_SIZE) : all;
      list.innerHTML = '';
      visible.forEach(p => list.appendChild(productCard(p)));
      count.textContent = plural(all.length, 'produit', 'produits');
      count.dataset.count = String(all.length);
      noResult.hidden = all.length > 0;
      noResult.textContent = all.length > 0 ? '' : `Aucun produit ne correspond à « ${state.query} ».`;
      loadMore.hidden = !(isPaginated() && all.length > PAGE_SIZE);
      list.dataset.query = state.query;
      list.dataset.category = state.category;
      list.dataset.sort = state.sort;
      list.dataset.displayed = String(visible.length);
    }

    async function refresh(factor) {
      const token = ++state.token;
      setLoading(true);
      await delay(factor);
      if (token !== state.token) return; // une requête plus récente est partie entre-temps
      state.results = matching();
      render();
      setLoading(false);
    }

    let debounce;
    search.addEventListener('input', () => {
      clearTimeout(debounce);
      // Recherche « debouncée » : rien ne se passe pendant 350 ms, puis appel asynchrone.
      debounce = setTimeout(() => {
        state.query = search.value.trim();
        state.expanded = false;
        refresh(0.6);
      }, 350);
    });

    category.addEventListener('change', () => {
      state.category = category.value;
      state.expanded = false;
      refresh(0.6); // le spinner recouvre immédiatement les anciennes cartes
    });

    sort.addEventListener('change', () => {
      state.sort = sort.value;
      render(); // tri synchrone, mais le DOM est entièrement reconstruit
    });

    loadMore.addEventListener('click', async () => {
      loadMore.disabled = true;
      loadMore.textContent = 'Chargement…';
      await delay(0.8);
      const already = list.querySelectorAll('.product-card').length;
      state.expanded = true;
      sorted(state.results).slice(already).forEach(p => list.appendChild(productCard(p)));
      list.dataset.displayed = String(list.querySelectorAll('.product-card').length);
      loadMore.hidden = true;
      loadMore.disabled = false;
      loadMore.textContent = 'Voir plus de produits';
    });

    list.addEventListener('click', event => {
      const button = event.target.closest('.add-to-cart');
      if (button && !button.disabled) addToCart(button);
    });

    refresh(1.0); // chargement initial
  }

  async function addToCart(button) {
    const id = button.closest('.product-card').dataset.productId;
    const p = product(id);
    button.disabled = true;
    button.textContent = 'Ajout…';
    await delay(0.5);
    const cart = getCart();
    const line = cart.find(l => l.id === id);
    if (line && line.qty >= MAX_QTY) {
      toast(`Quantité maximale atteinte pour « ${p.name} » (${MAX_QTY}).`, 'warning');
    } else {
      if (line) line.qty += 1; else cart.push({ id, qty: 1 });
      saveCart(cart);
      updateBadge();
      toast(`« ${p.name} » a été ajouté au panier.`);
    }
    button.textContent = 'Ajouté ✓';
    button.classList.add('added');
    setTimeout(() => {
      if (!button.isConnected) return;
      button.disabled = false;
      button.textContent = 'Ajouter au panier';
      button.classList.remove('added');
    }, 1200);
  }

  // ------------------------------------------------------------------ Page : panier
  function initPanier() {
    if (!requireAuth()) return;
    renderHeader('panier');
    renderFooter();

    const items = $('#cart-items');
    const empty = $('#cart-empty');
    const content = $('#cart-content');
    const checkout = $('#checkout-button');
    const clear = $('#clear-cart');
    const promoInput = $('#promo-code');
    const promoButton = $('#apply-promo');
    const promoMessage = $('#promo-message');

    function setBusy(busy) {
      items.dataset.state = busy ? 'updating' : 'ready';
      checkout.disabled = busy || getCart().length === 0;
    }

    function renderSummary() {
      const totals = computeTotals(getCart(), getPromo());
      setAmount($('#cart-subtotal'), totals.subtotal);
      setAmount($('#cart-discount'), totals.discount, '-' + formatCents(totals.discount));
      $('#cart-discount-row').hidden = totals.discount === 0;
      setAmount($('#cart-shipping'), totals.shipping, totals.shipping === 0 ? 'Offerte' : formatCents(totals.shipping));
      setAmount($('#cart-total'), totals.total);
      const missing = FREE_SHIPPING_CENTS - (totals.subtotal - totals.discount);
      const hint = $('#shipping-hint');
      hint.hidden = totals.shipping === 0;
      hint.textContent = `Plus que ${formatCents(missing)} pour profiter de la livraison offerte !`;
    }

    function render() {
      const cart = getCart();
      empty.hidden = cart.length > 0;
      content.hidden = cart.length === 0;
      items.innerHTML = '';
      cart.forEach(line => {
        const p = product(line.id);
        const li = document.createElement('li');
        li.className = 'cart-item';
        li.dataset.productId = p.id;
        li.innerHTML = `
          <div class="product-visual" aria-hidden="true">${p.icon}</div>
          <div>
            <div class="item-name">${escapeHtml(p.name)}</div>
            <div class="item-unit-price" data-cents="${p.priceCents}">${formatCents(p.priceCents)} / unité</div>
          </div>
          <div class="qty-box">
            <button type="button" class="secondary icon qty-minus" aria-label="Diminuer la quantité" ${line.qty <= 1 ? 'disabled' : ''}>−</button>
            <span class="item-qty">${line.qty}</span>
            <button type="button" class="secondary icon qty-plus" aria-label="Augmenter la quantité" ${line.qty >= MAX_QTY ? 'disabled title="Quantité maximale atteinte"' : ''}>+</button>
          </div>
          <div class="item-subtotal" data-cents="${p.priceCents * line.qty}">${formatCents(p.priceCents * line.qty)}</div>
          <button type="button" class="danger icon remove-item" aria-label="Supprimer ${escapeHtml(p.name)}">✕</button>`;
        items.appendChild(li);
      });
      renderSummary();
      updateBadge();
      setBusy(false);
    }

    async function updateLine(li, change) {
      const id = li.dataset.productId;
      li.classList.add(change === 0 ? 'removing' : 'updating');
      li.querySelectorAll('button').forEach(b => { b.disabled = true; });
      const spinner = document.createElement('span');
      spinner.className = 'spinner small row-spinner';
      li.appendChild(spinner);
      setBusy(true);
      await delay(change === 0 ? 0.3 : 0.5);
      let cart = getCart();
      if (change === 0) {
        cart = cart.filter(l => l.id !== id);
      } else {
        const line = cart.find(l => l.id === id);
        line.qty = Math.min(MAX_QTY, Math.max(1, line.qty + change));
      }
      saveCart(cart);
      render(); // la liste est reconstruite
    }

    items.addEventListener('click', event => {
      const li = event.target.closest('.cart-item');
      if (!li) return;
      if (event.target.closest('.qty-plus')) updateLine(li, +1);
      else if (event.target.closest('.qty-minus')) updateLine(li, -1);
      else if (event.target.closest('.remove-item')) updateLine(li, 0);
    });

    clear.addEventListener('click', () => {
      // Boîte de dialogue native : à gérer avec driver.switchTo().alert()
      if (window.confirm('Voulez-vous vraiment vider votre panier ?')) {
        saveCart([]);
        sessionStorage.removeItem('shoplab.promo');
        render();
        toast('Votre panier a été vidé.');
      }
    });

    promoButton.addEventListener('click', async () => {
      const code = promoInput.value.trim().toUpperCase();
      promoMessage.hidden = true;
      promoMessage.dataset.status = 'pending';
      promoButton.disabled = true;
      promoButton.textContent = 'Vérification…';
      await delay(0.7);
      if (PROMOS[code]) {
        sessionStorage.setItem('shoplab.promo', code);
        promoMessage.dataset.status = 'success';
        promoMessage.textContent = `Code ${code} appliqué : -${Math.round(PROMOS[code] * 100)} % sur vos articles.`;
      } else {
        sessionStorage.removeItem('shoplab.promo');
        promoMessage.dataset.status = 'error';
        promoMessage.textContent = 'Code promo invalide ou expiré.';
      }
      promoMessage.hidden = false;
      promoButton.disabled = false;
      promoButton.textContent = 'Appliquer';
      renderSummary();
    });

    checkout.addEventListener('click', () => { location.href = 'commande.html'; });

    render();
  }

  // ------------------------------------------------------------------ Page : paiement
  const VALIDATORS = {
    'firstname': v => v ? null : REQUIRED,
    'lastname': v => v ? null : REQUIRED,
    'email': v => !v ? REQUIRED : (/^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(v) ? null : 'Adresse e-mail invalide.'),
    'address': v => v ? null : REQUIRED,
    'zip': v => !v ? REQUIRED : (/^\d{5}$/.test(v) ? null : 'Le code postal doit contenir 5 chiffres.'),
    'city': v => v ? null : REQUIRED,
    'card-number': v => !v ? REQUIRED : (/^\d{16}$/.test(v.replace(/\s+/g, '')) ? null : 'Le numéro de carte doit contenir 16 chiffres.'),
    'card-expiry': v => {
      if (!v) return REQUIRED;
      const match = /^(\d{2})\/(\d{2})$/.exec(v);
      if (!match || +match[1] < 1 || +match[1] > 12) return 'Format attendu : MM/AA.';
      const now = new Date();
      const year = 2000 + Number(match[2]);
      const month = Number(match[1]);
      if (year < now.getFullYear() || (year === now.getFullYear() && month < now.getMonth() + 1)) return 'La carte est expirée.';
      return null;
    },
    'card-cvc': v => !v ? REQUIRED : (/^\d{3}$/.test(v) ? null : 'Le cryptogramme doit contenir 3 chiffres.'),
  };

  function initCommande() {
    if (!requireAuth()) return;
    if (getCart().length === 0) { location.replace('panier.html'); return; }
    renderHeader('commande');
    renderFooter();

    const form = $('#checkout-form');
    const payButton = $('#pay-button');
    const overlay = $('#payment-processing');
    const paymentError = $('#payment-error');
    const formErrors = $('#form-errors');

    const cart = getCart();
    const totals = computeTotals(cart, getPromo());
    $('#order-lines').innerHTML = cart.map(line => {
      const p = product(line.id);
      return `<li><span>${escapeHtml(p.name)} × ${line.qty}</span><span>${formatCents(p.priceCents * line.qty)}</span></li>`;
    }).join('');
    setAmount($('#checkout-shipping'), totals.shipping, totals.shipping === 0 ? 'Offerte' : formatCents(totals.shipping));
    setAmount($('#checkout-discount'), totals.discount, '-' + formatCents(totals.discount));
    $('#checkout-discount-row').hidden = totals.discount === 0;
    setAmount($('#checkout-total'), totals.total);

    function validate() {
      let errors = 0;
      Object.entries(VALIDATORS).forEach(([field, rule]) => {
        const input = document.getElementById(field);
        const message = rule(input.value.trim());
        const errorElement = document.getElementById('error-' + field);
        errorElement.textContent = message || '';
        errorElement.hidden = !message;
        input.setAttribute('aria-invalid', message ? 'true' : 'false');
        if (message) errors++;
      });
      formErrors.hidden = errors === 0;
      formErrors.textContent = errors === 0 ? '' : `Le formulaire contient ${plural(errors, 'erreur', 'erreurs')}.`;
      return errors === 0;
    }

    form.addEventListener('submit', async event => {
      event.preventDefault();
      paymentError.hidden = true;
      if (!validate()) return;

      payButton.disabled = true;
      payButton.textContent = 'Paiement en cours…';
      overlay.hidden = false;
      await delay(2.0);

      const cardNumber = $('#card-number').value.replace(/\s+/g, '');
      if (cardNumber === DECLINED_CARD) {
        overlay.hidden = true;
        payButton.disabled = false;
        payButton.textContent = 'Payer ' + formatCents(totals.total);
        paymentError.textContent = 'Paiement refusé par votre banque. Aucun montant n\'a été débité.';
        paymentError.hidden = false;
        return;
      }

      const order = {
        id: 'CMD-' + String(Math.floor(100000 + Math.random() * 900000)),
        user: currentUser(),
        createdAt: Date.now(),
        lines: cart.map(line => ({ id: line.id, name: product(line.id).name, qty: line.qty, unitCents: product(line.id).priceCents })),
        ...totals,
        customer: { firstname: $('#firstname').value.trim(), lastname: $('#lastname').value.trim(), city: $('#city').value.trim() },
      };
      saveOrders([order, ...getOrders()]);
      saveCart([]);
      sessionStorage.removeItem('shoplab.promo');
      location.href = 'confirmation.html?order=' + encodeURIComponent(order.id);
    });

    payButton.textContent = 'Payer ' + formatCents(totals.total);
  }

  // ------------------------------------------------------------------ Page : confirmation
  function initConfirmation() {
    if (!requireAuth()) return;
    renderHeader('confirmation');
    renderFooter();
    const order = getOrders().find(o => o.id === params.get('order'));
    if (!order) {
      $('#confirmation-title').textContent = 'Commande introuvable';
      $('#confirmation-details').hidden = true;
      return;
    }
    $('#order-number').textContent = order.id;
    setAmount($('#order-total'), order.total);
    $('#order-items-count').textContent = plural(order.items, 'article', 'articles');
    $('#order-customer').textContent = order.customer.firstname;
  }

  // ------------------------------------------------------------------ Page : mes commandes
  function orderStatus(order) {
    // Le statut évolue avec le temps : idéal pour démontrer FluentWait + polling.
    const k = (baseLatency() / 1000) * speedOf(order.user);
    const age = Date.now() - order.createdAt;
    if (age < 2500 * k) return { label: 'Paiement validé', css: 'paid' };
    if (age < 5000 * k) return { label: 'En préparation', css: 'preparing' };
    return { label: 'Expédiée', css: 'shipped' };
  }

  function initCommandes() {
    if (!requireAuth()) return;
    renderHeader('commandes');
    renderFooter();

    const container = $('#orders');
    const loader = $('#orders-loader');
    const table = $('#orders-table');
    const body = $('#orders-list');
    const empty = $('#orders-empty');
    const meta = $('#orders-updated');

    function render() {
      const orders = getOrders();
      empty.hidden = orders.length > 0;
      table.hidden = orders.length === 0;
      // Le tableau est entièrement reconstruit à chaque rafraîchissement (toutes les secondes).
      body.innerHTML = orders.map(o => {
        const status = orderStatus(o);
        return `<tr class="order-row" data-order-id="${o.id}">
            <td class="order-id">${o.id}</td>
            <td class="order-date">${new Date(o.createdAt).toLocaleString('fr-FR')}</td>
            <td class="order-items">${plural(o.items, 'article', 'articles')}</td>
            <td class="order-total" data-cents="${o.total}">${formatCents(o.total)}</td>
            <td><span class="status ${status.css} order-status">${status.label}</span></td>
          </tr>`;
      }).join('');
      meta.textContent = 'Dernière mise à jour : ' + new Date().toLocaleTimeString('fr-FR');
    }

    (async () => {
      await delay(0.8);
      loader.hidden = true;
      render();
      container.dataset.state = 'ready';
      setInterval(render, 1000);
    })();
  }

  // ------------------------------------------------------------------ Démarrage
  const pages = {
    login: initLogin,
    catalogue: initCatalogue,
    panier: initPanier,
    commande: initCommande,
    confirmation: initConfirmation,
    commandes: initCommandes,
  };
  const init = pages[document.body.dataset.page];
  if (init) init();
})();
