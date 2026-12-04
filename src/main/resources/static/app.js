const API = "/api";

const $ = (id) => document.getElementById(id);

async function getApi(path) {
    const response = await fetch(API + path);
    const json = await response.json();
    if (!response.ok) throw new Error(json.message || "Ошибка сервера");
    return json.data ?? [];
}

function money(value) {
    return new Intl.NumberFormat("ru-RU", {
        style: "currency",
        currency: "RUB",
        maximumFractionDigits: 0
    }).format(value);
}

async function loadServices() {
    const services = await getApi("/services");
    $("stat-services").textContent = services.length;

    $("services-grid").innerHTML = services.map((service, index) => `
        <article class="card service-card">
            <span class="card-number">0${index + 1}</span>
            <span class="tag">${service.style?.styleName || "Татуировка"}</span>
            <h3>${escapeHtml(service.serviceName)}</h3>
            <p>${escapeHtml(service.description || "Авторская татуировка")}</p>
            <div class="price">${money(service.price)} <small>/ ${service.durationMinutes} мин.</small></div>
        </article>
    `).join("");

    $("service").innerHTML = '<option value="">Выберите услугу</option>' +
        services.map(s => `<option value="${s.id}">${escapeHtml(s.serviceName)} — ${money(s.price)}</option>`).join("");
}

async function loadArtists() {
    const artists = await getApi("/artists");
    $("stat-artists").textContent = artists.length;

    $("artists-grid").innerHTML = artists.map(artist => `
        <article class="artist-card">
            <div class="artist-top">
                <div class="artist-initial">${escapeHtml((artist.name || "?").charAt(0))}</div>
                <div class="rating">★ ${artist.rating ?? "—"}</div>
            </div>
            <h3>${escapeHtml(artist.name)}</h3>
            <p><strong>${escapeHtml(artist.specialization || "Татуировка")}</strong> · ${artist.experienceYears ?? 0} лет опыта</p>
            <p>${escapeHtml(artist.bio || "Индивидуальный подход к каждой работе.")}</p>
        </article>
    `).join("");

    $("artist").innerHTML = '<option value="">Выберите мастера</option>' +
        artists.map(a => `<option value="${a.id}">${escapeHtml(a.name)} — ${escapeHtml(a.specialization || "")}</option>`).join("");
}

async function loadStyles() {
    const styles = await getApi("/styles");
    $("stat-styles").textContent = styles.length;

    $("styles-grid").innerHTML = styles.map(style => `
        <article class="style-card">
            <span class="style-score">★ ${style.popularityScore ?? 0}</span>
            <strong>${escapeHtml(style.styleName)}</strong>
            <p>${escapeHtml(style.description || "")}</p>
        </article>
    `).join("");
}

async function loadReviews() {
    const reviews = await getApi("/reviews");
    const approved = reviews.filter(r => r.isApproved !== false);
    $("stat-reviews").textContent = reviews.length;

    const list = (approved.length ? approved : reviews).slice(0, 4);
    $("reviews-grid").innerHTML = list.length ? list.map(review => `
        <article class="review-card">
            <div class="stars">${"★".repeat(Math.max(0, Math.min(5, review.rating || 0)))}</div>
            <p>“${escapeHtml(review.comment || "Отличная работа!")}"</p>
            <div class="review-author">${escapeHtml(((review.client?.firstName || "") + " " + (review.client?.lastName || "")).trim() || "Клиент")} · ${escapeHtml(review.artist?.name || "Мастер")}</div>
        </article>
    `).join("") : '<div class="loading">Пока нет отзывов</div>';
}

async function createOrFindClient() {
    const payload = {
        firstName: $("firstName").value.trim(),
        lastName: $("lastName").value.trim(),
        email: $("email").value.trim(),
        phone: $("phone").value.trim()
    };

    const createResponse = await fetch(API + "/clients", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
    });

    const createJson = await createResponse.json();

    if (createResponse.ok) return createJson.data;

    if (createResponse.status === 400 && String(createJson.message || "").toLowerCase().includes("email")) {
        const clients = await getApi("/clients");
        const existing = clients.find(c => c.email?.toLowerCase() === payload.email.toLowerCase());
        if (existing) return existing;
    }

    throw new Error(createJson.message || "Не удалось сохранить данные клиента");
}

async function bookAppointment(event) {
    event.preventDefault();
    const message = $("booking-message");
    const button = document.querySelector(".submit-button");

    message.className = "form-message";
    message.textContent = "Отправляем данные...";
    button.disabled = true;
    button.textContent = "Отправка...";

    try {
        const client = await createOrFindClient();

        const appointment = {
            client: { id: client.id },
            artist: { id: Number($("artist").value) },
            service: { id: Number($("service").value) },
            appointmentDate: $("date").value,
            appointmentTime: $("time").value,
            notes: $("notes").value.trim()
        };

        const response = await fetch(API + "/appointments", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(appointment)
        });

        const result = await response.json();

        if (!response.ok) throw new Error(result.message || "Не удалось оформить запись");

        message.className = "form-message success";
        message.innerHTML = `<strong>Запись №${result.data.id} создана!</strong><br>
            Дата: ${result.data.appointmentDate}, время: ${result.data.appointmentTime}. 
            Статус: ${result.data.status}.`;
        $("booking-form").reset();
        setMinDate();
    } catch (error) {
        message.className = "form-message error";
        message.textContent = error.message;
    } finally {
        button.disabled = false;
        button.textContent = "Забронировать сеанс";
    }
}

function setMinDate() {
    const today = new Date();
    const localDate = new Date(today.getTime() - today.getTimezoneOffset() * 60000)
        .toISOString().split("T")[0];
    $("date").min = localDate;
    if (!$("date").value) $("date").value = localDate;
}

function escapeHtml(value) {
    return String(value ?? "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}

async function init() {
    setMinDate();
    $("booking-form").addEventListener("submit", bookAppointment);

    const tasks = [
        ["services", loadServices],
        ["artists", loadArtists],
        ["styles", loadStyles],
        ["reviews", loadReviews]
    ];

    const results = await Promise.allSettled(tasks.map(([, task]) => task()));
    results.forEach((result, index) => {
        if (result.status === "rejected") {
            const [name] = tasks[index];
            console.error(`Не удалось загрузить раздел ${name}:`, result.reason);
        }
    });
}

init();
