"use strict";

const byId = (id) => document.getElementById(id);
const pad = (day) => String(day).padStart(2, "0");
const element = (tag, label, className) => {
  const node = document.createElement(tag);
  if (label !== undefined) node.textContent = label;
  if (className) node.className = className;
  return node;
};
const labelDate = new Intl.DateTimeFormat("en-IN", {
  day: "numeric", month: "short", year: "numeric", timeZone: "UTC",
});
const datestr = (date) => {
  const day = new Date(date + "T00:00:00Z");
  return Number.isNaN(day.valueOf()) ? date : labelDate.format(day);
};
const statuses = {
  Pending: "pending",
  "In progress": "started",
  Passed: "done",
  "Retry needed": "retry",
};
const ui = { data: null, selected: null, mode: "session", loading: false };
const dialog = byId("editor");
const form = byId("entry-form");

function notice(message, failed = false) {
  const banner = byId("notice");
  banner.textContent = message;
  banner.dataset.error = String(failed);
  banner.hidden = !message;
}

function selectedDay() {
  return ui.data.days.find((day) => day.day === ui.selected);
}

function timeText(minutes) {
  const hours = Math.floor(minutes / 60);
  const remaining = minutes % 60;
  return hours === 0 ? `${minutes}m` : `${hours}h${remaining ? ` ${remaining}m` : ""}`;
}

function renderSummary() {
  const { days, sessions } = ui.data;
  const passed = days.filter((day) => day.status === "Passed").length;
  const study = sessions.filter((session) => !session.block.endsWith(" · Assessment"));
  const active = new Set(study.map((session) => session.date)).size;
  const minutes = study.reduce((sum, session) => sum + (/^\d+$/.test(session.minutes) ? Number(session.minutes) : 0), 0);
  byId("passed").textContent = passed;
  byId("course-progress").value = passed;
  byId("time-logged").textContent = timeText(minutes);
  byId("study-days").textContent = active;
  byId("xp").textContent = 10 * active + 40 * passed;

  const firstPhase = days.slice(0, 10).filter((day) => day.status === "Passed").length;
  const milestones = [
    ["First session", "Log a study block", study.length ? 1 : 0, 1],
    ["First lesson passed", "Clear the rubric and critical tests", passed, 1],
    ["Five study dates", "Study on five actual dates", active, 5],
    ["Venue and FX phase", "Pass the first ten lessons", firstPhase, 10],
    ["Half the semester", "Pass 23 lessons", passed, 23],
    ["Semester complete", "Pass all 45 lessons", passed, 45],
  ];
  byId("milestones").replaceChildren(...milestones.map(([name, detail, count, target]) => {
    const row = element("li");
    const copy = element("div");
    copy.append(element("strong", name), element("small", detail));
    row.append(copy, element("span", count >= target ? "Earned" : `${count} / ${target}`, "milestone-count"));
    return row;
  }));
}

function renderFocus() {
  const choice = selectedDay();
  const next = ui.data.days.find((day) => day.status !== "Passed");
  byId("focus-label").textContent = next?.day === choice.day ? "Next lesson" : "Selected lesson";
  byId("focus-day").textContent = `Day ${pad(choice.day)} · ${choice.status}`;
  byId("focus-title").textContent = choice.title;
  const studied = new Set(ui.data.sessions.filter((session) => session.block.startsWith(`Day ${pad(choice.day)} · `))
    .map((session) => session.block.split(" · ")[1]));
  const upcoming = choice.hours.find((hour) => !studied.has(hour.block));
  const task = choice.next !== "—" ? choice.next : upcoming?.task ||
    (choice.status === "Passed" ? "Choose another lesson or log follow-up practice." : "Review your exit ticket and mark this lesson.");
  byId("focus-task").textContent = task;
  byId("focus-note").textContent = choice.score !== "—"
    ? `Score ${choice.score}/12 · Planned ${datestr(choice.planned)}`
    : `Planned ${datestr(choice.planned)}${upcoming ? ` · ${upcoming.time} IST` : ""}`;
  byId("brief").href = `/lesson/${pad(choice.day)}`;
  byId("mark-focus").hidden = choice.status === "Passed";
}

function renderRoadmap() {
  const phases = byId("phases");
  const retained = phases.contains(document.activeElement) ? document.activeElement.dataset.day : null;
  phases.replaceChildren(...ui.data.phases.map(([start, end, name]) => {
    const phase = element("section", undefined, "phase");
    const members = ui.data.days.slice(start - 1, end);
    const passed = members.filter((day) => day.status === "Passed").length;
    const title = element("h3", name);
    title.append(element("span", `${passed} / ${members.length} passed`));
    const tiles = element("div", undefined, "tiles");
    for (const { day, status, title } of members) {
      const button = element("button", pad(day), `tile ${statuses[status] || "pending"}`);
      button.type = "button";
      button.title = title;
      button.dataset.day = day;
      button.setAttribute("aria-label", `Day ${day}, ${title}, ${status}`);
      button.setAttribute("aria-pressed", String(day === ui.selected));
      button.addEventListener("click", () => {
        ui.selected = day;
        renderFocus();
        renderRoadmap();
        if (window.matchMedia("(max-width: 690px)").matches) {
          byId("focus-title").tabIndex = -1;
          byId("focus-title").focus();
        }
      });
      tiles.append(button);
    }
    phase.append(title, tiles);
    return phase;
  }));
  if (retained) phases.querySelector(`[data-day="${retained}"]`)?.focus({ preventScroll: true });
}

function renderHistory() {
  const sessions = [...ui.data.sessions].reverse().sort((a, b) => b.date.localeCompare(a.date));
  byId("empty-log").hidden = sessions.length > 0;
  byId("history-wrap").hidden = sessions.length === 0;
  byId("history").replaceChildren(...sessions.map(({ date, time, minutes, block, activity, evidence, next }) => {
    const tr = element("tr");
    const when = element("td", datestr(date));
    if (time !== "—") when.append(element("small", time));
    const result = element("td", activity);
    if (evidence !== "—") result.append(element("small", evidence));
    if (next !== "—") result.append(element("small", `Next: ${next}`));
    tr.append(when, element("td", block), result, element("td", minutes === "—" ? minutes : `${minutes} min`));
    return tr;
  }));
}

function update(snapshot) {
  ui.data = snapshot;
  ui.selected ??= snapshot.days.find((day) => day.status !== "Passed")?.day ?? snapshot.days.at(-1).day;
  renderSummary();
  renderFocus();
  renderRoadmap();
  renderHistory();
}

async function readProgress() {
  const reply = await fetch("/api/progress");
  const payload = await reply.json();
  if (!reply.ok) throw new Error(payload.error || "Could not load study progress.");
  update(payload);
}

function option(value, label) {
  const node = element("option", label);
  node.value = value;
  return node;
}

function updateFormLesson() {
  const day = ui.data.days[Number(byId("entry-day").value) - 1];
  byId("editor-lesson").textContent = `Day ${pad(day.day)} · ${day.title}`;
  const blocks = byId("entry-block");
  const seen = new Set(ui.data.sessions.filter((session) => session.block.startsWith(`Day ${pad(day.day)} · `))
    .map((session) => session.block.split(" · ")[1]));
  blocks.replaceChildren(...day.hours.map((hour) => option(hour.block, `${hour.block} · ${hour.time} IST`)),
    option("Catch-up", "Catch-up or retry"));
  blocks.value = day.hours.find((hour) => !seen.has(hour.block))?.block || "Catch-up";
}

function openEditor(mode) {
  if (!ui.data) return notice("Load progress before adding an entry.", true);
  if (mode === "assessment" && !ui.data.sessions.some(
    (session) => session.block.startsWith("Day " + pad(ui.selected) + " · ") && !session.block.endsWith(" · Assessment"),
  )) return notice("Log a study session for this lesson before marking it.", true);
  ui.mode = mode;
  form.reset();
  const marking = mode === "assessment";
  byId("editor-title").textContent = marking ? "Mark a lesson" : "Log a study session";
  byId("save-entry").textContent = marking ? "Save assessment" : "Save session";
  byId("entry-date").value = ui.data.today;
  byId("entry-date").max = ui.data.today;
  byId("entry-day").replaceChildren(...ui.data.days.map(({ day, title, status }) => {
    const node = option(day, `Day ${pad(day)} · ${title}`);
    node.disabled = marking && status === "Passed";
    return node;
  }));
  byId("entry-day").value = ui.selected;
  byId("session-fields").hidden = marking;
  byId("assessment-fields").hidden = !marking;
  for (const field of byId("session-fields").querySelectorAll("input, textarea, select")) field.disabled = marking;
  byId("entry-evidence").required = marking;
  byId("evidence-label").querySelector("span").textContent = marking ? "Assessment evidence" : "Result or evidence";
  byId("rubric-rows").replaceChildren(...(marking ? ui.data.rubric.map((criterion, index) => {
    const label = element("label", criterion, "rubric-row");
    const score = document.createElement("select");
    score.id = `mark-${index}`;
    score.required = true;
    score.append(option("", "Choose"), option(0, "0"), option(1, "1"), option(2, "2"));
    label.append(score);
    return label;
  }) : []));
  byId("form-error").hidden = true;
  updateFormLesson();
  dialog.showModal();
}

async function submit(event) {
  event.preventDefault();
  if (ui.loading) return;
  ui.loading = true;
  byId("save-entry").disabled = true;
  byId("form-error").hidden = true;
  const day = Number(byId("entry-day").value);
  const data = { revision: ui.data.revision, day, date: byId("entry-date").value,
    evidence: byId("entry-evidence").value, next: byId("entry-next").value };
  if (ui.mode === "session") {
    const minutes = byId("entry-minutes").value;
    Object.assign(data, { block: byId("entry-block").value, activity: byId("entry-activity").value,
      minutes: minutes ? Number(minutes) : null, start: byId("entry-start").value, end: byId("entry-end").value });
  } else {
    data.marks = Array.from(byId("rubric-rows").querySelectorAll("select"), (field) => Number(field.value));
    data.critical = byId("entry-critical").checked;
  }
  try {
    const reply = await fetch(`/api/${ui.mode}`, {
      method: "POST",
      headers: { "Content-Type": "application/json", "X-TradingLab-Client": "dashboard" },
      body: JSON.stringify(data),
    });
    const result = await reply.json();
    if (reply.status === 409) await readProgress();
    if (!reply.ok) throw new Error(result.error || "Could not save the entry.");
    ui.selected = day;
    update(result);
    dialog.close();
    notice(ui.mode === "assessment"
      ? `Assessment saved · Day ${pad(day)} · ${selectedDay().status}` : `Session saved · Day ${pad(day)}`);
  } catch (error) {
    byId("form-error").textContent = error.message;
    byId("form-error").hidden = false;
  } finally {
    byId("save-entry").disabled = false;
    ui.loading = false;
  }
}

for (const id of ["log-top", "log-focus", "log-bottom"]) byId(id).addEventListener("click", () => openEditor("session"));
byId("mark-focus").addEventListener("click", () => openEditor("assessment"));
for (const id of ["close-editor", "cancel-editor"]) byId(id).addEventListener("click", () => dialog.close());
byId("entry-day").addEventListener("change", updateFormLesson);
byId("refresh").addEventListener("click", () => readProgress()
  .then(() => notice("Progress refreshed."))
  .catch((error) => notice(error.message, true)));
form.addEventListener("submit", submit);
readProgress().catch((error) => notice(error.message, true));
