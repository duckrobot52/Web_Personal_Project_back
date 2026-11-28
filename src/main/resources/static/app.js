// 모든 페이지가 같이 쓰는 코드: API 호출, 로그인 정보, 장바구니, 헤더/푸터, 상품 카드
const API = ""; // back 이 페이지를 직접 제공하므로 같은 주소

const $ = (sel, root = document) => root.querySelector(sel);
const won = n => Number(n).toLocaleString("ko-KR");
const esc = s => String(s ?? "").replace(/[&<>"']/g, c => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
const params = new URLSearchParams(location.search);

async function api(path, opts = {}) {
  let res;
  try {
    res = await fetch(API + path, { ...opts, headers: { "Content-Type": "application/json" }, signal: AbortSignal.timeout(10000) });
  } catch {
    throw new Error("서버에 연결하지 못했습니다. 잠시 후 다시 시도하세요.");
  }
  if (res.status === 204) return null;
  const body = await res.json().catch(() => null);
  if (!res.ok) throw new Error(body?.detail || "요청을 처리하지 못했습니다. (" + res.status + ")");
  return body;
}

// 로그인 정보 (보안 기능이 켜지면 토큰으로 바꾼다)
const auth = {
  get user() { return JSON.parse(localStorage.getItem("user") || "null"); },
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

function thumb(g) {
  if (g.imageUrl) return '<div class="thumb"><img src="' + esc(g.imageUrl) + '" alt="" loading="lazy"></div>';
  const [tint, tone] = CAT_STYLE[g.category] || ["#EEF1F4", "#15263A"];
  return '<div class="thumb" style="--tint:' + tint + ';--tone:' + tone + '" aria-hidden="true">' +
    '<span class="mark">' + esc((g.category || g.goodsName).slice(0, 1)) + '</span>' +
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
          ? '<span>' + esc(user.userName) + '님</span><a href="/orders.html">주문내역</a><button type="button" id="logoutBtn">로그아웃</button>'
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
