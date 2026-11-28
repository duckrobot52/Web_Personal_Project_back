// 모든 페이지가 같이 쓰는 코드: API 호출, 로그인 정보, 장바구니, 헤더/푸터, 상품 카드
const API = ""; // back 이 페이지를 직접 제공하므로 같은 주소

const $ = (sel, root = document) => root.querySelector(sel);
const won = n => Number(n).toLocaleString("ko-KR");
const esc = s => String(s ?? "").replace(/[&<>"']/g, c => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
const params = new URLSearchParams(location.search);

async function api(path, opts = {}) {
  let res;
  try {
    const headers = { "Content-Type": "application/json" };
    if (auth.user) headers.Authorization = "Bearer " + auth.user.token;
    res = await fetch(API + path, { ...opts, headers, signal: AbortSignal.timeout(10000) });
  } catch {
    throw new Error("서버에 연결하지 못했습니다. 잠시 후 다시 시도하세요.");
  }
  if (res.status === 204) return null;
  const body = await res.json().catch(() => null);
  // 내용 없는 401 = 토큰이 없거나 만료됨 → 다시 로그인 (비밀번호 틀림 같은 401 은 detail 이 있다)
  if (res.status === 401 && !body?.detail) {
    auth.logout();
    location.href = "/login.html?next=" + encodeURIComponent(location.pathname + location.search);
    throw new Error("로그인이 만료되었습니다. 다시 로그인하세요.");
  }
  if (!res.ok) throw new Error(body?.detail || "요청을 처리하지 못했습니다. (" + res.status + ")");
  return body;
}

// 로그인 정보: 회원 정보 + JWT. 토큰이 없는 예전 로그인 정보는 로그아웃 상태로 본다
const auth = {
  get user() { const u = JSON.parse(localStorage.getItem("user") || "null"); return u?.token ? u : null; },
  set(user) { localStorage.setItem("user", JSON.stringify(user)); },
  logout() { localStorage.removeItem("user"); },
};

// 장바구니: { goodsId: qty }. 가격과 재고는 볼 때마다 서버에서 다시 받는다
const cart = {
  get items() { return JSON.parse(localStorage.getItem("cart") || "{}"); },
  save(items) { localStorage.setItem("cart", JSON.stringify(items)); renderCartCount(); },
  add(id, qty) { const it = this.items; it[id] = (it[id] || 0) + qty; this.save(it); },
  set(id, qty) { const it = this.items; it[id] = qty; this.save(it); },
  remove(id) { const it = this.items; delete it[id]; this.save(it); },
  clear() { this.save({}); },
  get count() { return Object.keys(this.items).length; },
};

// 카테고리별 타일 색
const CAT_STYLE = {
  "디지털": ["#E6EEFA", "#1E4E8C"], "가전": ["#E8F2EF", "#1F6B55"], "주방": ["#FBEDE3", "#9A4A17"],
  "생활": ["#F1ECF8", "#5A3F86"], "패션": ["#F7E9EE", "#8C2F52"], "뷰티": ["#FCEFF3", "#A63A62"],
  "식품": ["#F3F1E2", "#6B6417"], "스포츠": ["#E5F3F6", "#1B6575"],
};

// 카테고리 그림(24x24 선 아이콘)
const CAT_ICON = {
  "가전": '<rect x="4" y="2.5" width="16" height="19" rx="2"/><path d="M4 7.5h16M7 5h.01M10 5h.01"/><circle cx="12" cy="14.5" r="4.5"/><path d="M8.5 14.5q1.75-1.5 3.5 0t3.5 0"/>',
  "디지털": '<rect x="4.5" y="4.5" width="15" height="11" rx="1.5"/><path d="M2 19h20M10 19v-.5h4v.5"/>',
  "뷰티": '<path d="M7 21.5v-8h6v8zM8.5 13.5V9h3v4.5M8.5 9V4.5l3-2V9"/><path d="M16 21.5v-6a2 2 0 0 1 4 0v6zM17 13.5v-2h2v2"/>',
  "생활": '<path d="M8 3h8l3 9H5zM12 12v7M8 21.5c0-1.5 1.8-2.5 4-2.5s4 1 4 2.5zM16 12v4"/>',
  "스포츠": '<circle cx="12" cy="12" r="9.5"/><path d="M2.5 12h19M12 2.5v19M5.3 5.3c4 3.5 4 9.9 0 13.4M18.7 5.3c-4 3.5-4 9.9 0 13.4"/>',
  "식품": '<path d="M12 7.5C10 5.5 4 6 4 12.5c0 4.5 3 9 5.5 9 1 0 1.5-.6 2.5-.6s1.5.6 2.5.6c2.5 0 5.5-4.5 5.5-9C20 6 14 5.5 12 7.5zM12 7.5c0-2.5 1-4 3-5"/>',
  "주방": '<path d="M5 10.5h14V18a3 3 0 0 1-3 3H8a3 3 0 0 1-3-3zM2 12h3M19 12h3M4 10.5h16M5.5 10.5a6.5 3.5 0 0 1 13 0M12 7V5M10.5 5h3"/>',
  "패션": '<path d="M8.5 3 3 6l2 5 2.5-1v11h9V10l2.5 1 2-5-5.5-3a3.5 3 0 0 1-7 0z"/>',
};

// 아이콘이 없는 카테고리는 첫 글자를 보여 준다
function catMark(category, fallbackName) {
  return CAT_ICON[category]
    ? '<svg class="mark icon" viewBox="0 0 24 24" aria-hidden="true">' + CAT_ICON[category] + '</svg>'
    : '<span class="mark" aria-hidden="true">' + esc((category || fallbackName || "").slice(0, 1)) + '</span>';
}

function thumb(g) {
  if (g.imageUrl) return '<div class="thumb"><img src="' + esc(g.imageUrl) + '" alt="" loading="lazy"></div>';
  const [tint, tone] = CAT_STYLE[g.category] || ["#EEF1F4", "#15263A"];
  return '<div class="thumb" style="--tint:' + tint + ';--tone:' + tone + '" aria-hidden="true">' +
    catMark(g.category, g.goodsName) +
    '<span class="cat-name">' + esc(g.category || "") + '</span></div>';
}

function productCard(g) {
  const out = g.stock === 0;
  const badges = out ? "" :
    '<span class="badge free">무료배송</span>' + (g.stock <= 5 ? '<span class="badge low">' + g.stock + '개 남음</span>' : "");
  return '<li class="card' + (out ? " soldout" : "") + '"><a href="/product.html?id=' + encodeURIComponent(g.goodsId) + '">' +
    thumb(g) +
    '<span class="name">' + esc(g.goodsName) + '</span>' +
    '<span class="price">' + won(g.goodsPrice) + '<small>원</small></span>' +
    '<span class="badges">' + badges + '</span></a></li>';
}

let toastTimer;
function toast(msg, { err = false, link } = {}) {
  let t = $("#toast");
  if (!t) { t = document.createElement("div"); t.id = "toast"; t.className = "toast"; t.setAttribute("role", "status"); document.body.append(t); }
  t.innerHTML = "<span>" + esc(msg) + "</span>" + (link ? '<a href="' + link.href + '">' + esc(link.text) + "</a>" : "");
  t.className = "toast show" + (err ? " err" : "");
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => t.className = "toast", 3500);
}

function renderCartCount() {
  const el = $("#cartCount");
  if (el) el.textContent = cart.count;
}

const calm = matchMedia("(prefers-reduced-motion: reduce)").matches;

// 장바구니 담기: 상품 사진의 복사본이 포물선을 그리며 헤더의 장바구니로 날아가 들어간다
function flyToCart(fromEl) {
  const to = $("#cartCount");
  if (calm || !fromEl || !to) return;
  const a = fromEl.getBoundingClientRect(), b = to.getBoundingClientRect();
  const ghost = fromEl.cloneNode(true);
  ghost.removeAttribute("id");
  Object.assign(ghost.style, { position: "fixed", left: a.left + "px", top: a.top + "px", width: a.width + "px", height: a.height + "px", margin: 0, zIndex: 60, pointerEvents: "none", viewTransitionName: "none" });
  document.body.append(ghost);
  const dx = b.left + b.width / 2 - (a.left + a.width / 2), dy = b.top + b.height / 2 - (a.top + a.height / 2);
  const s = 24 / a.width;
  ghost.animate([
    { transform: "translate(0,0) scale(1) rotate(0)", borderRadius: "16px", opacity: 1 },
    { transform: `translate(${dx * .45}px, ${dy * .55 - 60}px) scale(.45) rotate(-14deg)`, borderRadius: "40%", opacity: 1, offset: .5 },
    { transform: `translate(${dx}px, ${dy}px) scale(${s}) rotate(10deg)`, borderRadius: "50%", opacity: .2 },
  ], { duration: 820, easing: "cubic-bezier(.45,0,.25,1)" }).finished.then(() => {
    ghost.remove();
    to.classList.remove("bump"); void to.offsetWidth; to.classList.add("bump");
  });
}

// 누른 카드의 사진에 이름을 붙여 두면 상세 페이지 사진으로 이어지며 커진다
document.addEventListener("click", e => {
  const a = e.target.closest?.(".card a");
  if (!a) return;
  document.querySelectorAll(".card .thumb").forEach(t => t.style.viewTransitionName = "");
  a.querySelector(".thumb").style.viewTransitionName = "goods-photo";
});

async function renderChrome() {
  const user = auth.user;
  const here = location.pathname + location.search;
  const header = document.createElement("header");
  header.className = "site-header";
  header.innerHTML =
    '<div class="container">' +
      '<div class="util">' +
        (user
          ? '<span>' + esc(user.userName) + '님</span><a href="/mypage.html">마이페이지</a><a href="/orders.html">주문내역</a><button type="button" id="logoutBtn">로그아웃</button>'
          : '<a href="/login.html?next=' + encodeURIComponent(here) + '">로그인</a><a href="/login.html?mode=signup&next=' + encodeURIComponent(here) + '">회원가입</a>') +
      '</div>' +
    '</div>' +
    '<div class="container bar">' +
      '<a class="logo" href="/">동네 진열대</a>' +
      '<form class="search" role="search" action="/shop.html">' +
        '<label class="sr-only" for="q">상품 검색</label>' +
        '<input id="q" name="keyword" type="search" placeholder="찾는 상품을 입력하세요" value="' + esc(params.get("keyword") || "") + '">' +
        '<button type="submit">검색</button>' +
      '</form>' +
      '<a class="cart-link" href="/cart.html">장바구니 <span class="cart-count" id="cartCount">0</span></a>' +
    '</div>' +
    '<nav class="container cats" aria-label="카테고리" id="catNav"><a href="/shop.html?category=">전체</a></nav>';
  document.body.prepend(header);

  const footer = document.createElement("footer");
  footer.className = "site-footer";
  footer.innerHTML =
    '<div class="container cols">' +
      '<div><strong>동네 진열대</strong><p>생활에 필요한 물건을 골라 담아 집 앞까지 보내 드립니다.</p></div>' +
      '<div><strong>고객센터</strong><p>평일 10:00 ~ 18:00 (점심 12:00 ~ 13:00)<br>주말과 공휴일은 쉽니다.</p></div>' +
      '<div><strong>배송과 교환</strong><p>전 상품 무료배송<br>받은 날부터 7일 안에 교환·반품할 수 있습니다.</p></div>' +
    '</div>';
  document.body.append(footer);

  renderCartCount();
  $("#logoutBtn")?.addEventListener("click", () => { auth.logout(); location.href = "/"; });

  try {
    const cats = await api("/api/goods/categories");
    const current = location.pathname === "/shop.html" ? (params.get("category") || "") : null;
    $("#catNav").innerHTML = ['', ...cats].map(c =>
      '<a href="/shop.html?category=' + encodeURIComponent(c) + '"' +
      (current === c ? ' aria-current="page"' : "") + '>' + (c ? esc(c) : "전체") + '</a>').join("");
  } catch { /* 카테고리를 못 받아도 페이지는 계속 보여 준다 */ }
}

function requireLogin() {
  if (auth.user) return true;
  location.href = "/login.html?next=" + encodeURIComponent(location.pathname + location.search);
  return false;
}

renderChrome();
