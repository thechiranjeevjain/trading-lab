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
const ui = { data: null, selected: null, mode: "session", round: null, loading: false };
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
  const study = sessions.filter((session) => !session.block.endsWith(" · Assessment")).concat(ui.data.roundAttempts);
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
    ["First senior round passed", "Meet a senior-round rubric and its critical check",
      ui.data.rounds.filter((round) => round.status === "Passed").length, 1],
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

function studyRows(rows) {
  return rows.map((links) => {
    const row = element("li");
    for (const { label, href } of links) {
      if (row.hasChildNodes()) row.append(" · ");
      const link = element("a", label + " ↗");
      link.href = href;
      link.target = "_blank";
      link.rel = "noopener";
      row.append(link);
    }
    return row;
  });
}

function selectLesson(day, focus = false) {
  ui.selected = day;
  renderFocus();
  renderRoadmap();
  if (focus) {
    byId("focus-title").tabIndex = -1;
    byId("focus-title").focus();
  }
}

function renderReadiness(choice) {
  const { state, prerequisites, blockers, evidence } = choice.readiness;
  byId("prerequisites").hidden = false;
  byId("readiness-note").textContent = state === "Passed" ? "Your lesson pass is recorded."
    : blockers.length ? "Pass the open prerequisites to unlock this lesson."
    : prerequisites.length ? "All prerequisites passed. This lesson is ready." : "This lesson is ready to start.";
  byId("prerequisite-list").replaceChildren(...prerequisites.map((number) => {
    const prior = ui.data.days[number - 1];
    const row = element("li");
    const button = element("button", `Day ${pad(number)} · ${prior.title}`, "prerequisite-link");
    button.type = "button";
    button.addEventListener("click", () => selectLesson(number, true));
    row.append(button, prior.status === "Passed" ? " · Passed" : " · Pass needed");
    return row;
  }));
  const opened = ui.data.days.filter(({ readiness }) => readiness.state === "Blocked" &&
    readiness.blockers.length === 1 && readiness.blockers[0] === choice.day);
  byId("opens-next").textContent = opened.length
    ? `Passing this lesson opens ${opened.map((day) => `Day ${pad(day.day)}`).join(", ")}.` : "";

  const checks = byId("lesson-checks");
  checks.hidden = false;
  if (checks.dataset.day !== String(choice.day)) checks.open = false;
  checks.dataset.day = choice.day;
  byId("pass-evidence").textContent = `Syllabus evidence · ${evidence}`;
  const groups = choice.checks.tests.map(({ label, commands, guide }) => {
    const group = element("section");
    const heading = element("h3", label);
    group.append(heading);
    if (guide) {
      const link = element("a", "Track guide ↗", "brief");
      link.href = guide;
      link.target = "_blank";
      link.rel = "noopener";
      group.append(link);
    }
    const pre = element("pre");
    pre.append(element("code", commands.join("\n")));
    group.append(pre);
    return group;
  });
  byId("test-commands").replaceChildren(...groups);
  byId("viva-questions").replaceChildren(...choice.checks.quiz.map((question) => element("li", question)));
  const checkpoint = choice.checks.testDesign;
  byId("test-design").hidden = !checkpoint;
  byId("test-design-slot").textContent = checkpoint?.slot ?? "";
  byId("test-design-prompt").textContent = checkpoint?.prompt ?? "";
}

function renderFocus() {
  const choice = selectedDay();
  byId("focus-ai").textContent = choice.aiPractice;
  const next = ui.data.days[ui.data.nextDay - 1];
  const resuming = choice.resume?.state === "In progress";
  byId("focus-label").textContent = next?.day === choice.day ? (resuming ? "Resume lesson" : "Next lesson") : "Selected lesson";
  const nextButton = byId("next-ready");
  nextButton.hidden = !next || next.day === choice.day;
  if (next) {
    nextButton.textContent = `Next ready · Day ${pad(next.day)}`;
    nextButton.dataset.day = next.day;
  }
  byId("focus-day").textContent = `Day ${pad(choice.day)} · ${choice.readiness.state}${choice.status === "Retry needed" || choice.status === "In progress" ? ` · ${choice.status}` : ""}`;
  byId("focus-title").textContent = choice.title;
  renderReadiness(choice);
  const upcoming = choice.status === "Passed" ? null : choice.resume;
  let task = "Review your exit ticket and mark this lesson.";
  if (choice.status === "Passed") task = "Choose another lesson or log follow-up practice.";
  if (upcoming) task = upcoming.next !== "—" ? upcoming.next : upcoming.task;
  if (choice.status === "Retry needed" && choice.next !== "—") task = choice.next;
  byId("focus-task").textContent = task;
  byId("focus-note").textContent = choice.score !== "—"
    ? `Score ${choice.score}/12 · Planned ${datestr(choice.planned)}`
    : `Planned ${datestr(choice.planned)}`;
  const block = byId("focus-block");
  block.hidden = !upcoming;
  if (upcoming) block.textContent = `${upcoming.block} · ${upcoming.state} · ${upcoming.time} IST`;
  const recentPractice = ui.data.sessions.findLast((session) =>
    session.block.startsWith(`Day ${pad(choice.day)} · `) && session.practice !== "—");
  const practiceSummary = byId("focus-practice");
  practiceSummary.hidden = !recentPractice;
  if (recentPractice) practiceSummary.textContent = `Latest reported practice · ${recentPractice.practice}`;
  byId("brief").href = `/lesson/${pad(choice.day)}`;
  byId("dsa-brief").href = `/dsa/${pad(choice.day)}`;
  const { usage, practice, review } = choice.studyLinks;
  byId("study-links").hidden = !practice.length && !review.length;
  byId("study-links-usage").textContent = usage;
  byId("study-practice").hidden = !practice.length;
  byId("study-practice").replaceChildren(...studyRows(practice));
  byId("study-review").open = false;
  byId("study-review").hidden = !review.length;
  byId("study-references").replaceChildren(...studyRows(review));
  byId("mark-focus").hidden = choice.status === "Passed";
  const scheduled = ui.data.rounds.filter((round) => round.day === choice.day);
  const roundLinks = byId("focus-rounds");
  roundLinks.hidden = scheduled.length === 0;
  roundLinks.replaceChildren(...scheduled.map((round) => {
    const link = element("a", `${round.block} · ${round.title} ↗`);
    link.href = `#round-${round.id}`;
    link.addEventListener("click", (event) => {
      event.preventDefault();
      byId("round-filter").value = "";
      renderSenior();
      const card = byId("round-" + round.id);
      card.open = true;
      card.querySelector("summary").focus();
      card.scrollIntoView({block: "nearest"});
    });
    return link;
  }));
}

function renderRoadmap() {
  if (!ui.data) return;
  const phases = byId("phases");
  const retained = phases.contains(document.activeElement) ? document.activeElement.dataset.day : null;
  const filter = byId("roadmap-filter").value;
  const count = { Ready: 0, Blocked: 0, Passed: 0 };
  for (const day of ui.data.days) count[day.readiness.state] += 1;
  byId("readiness-count").textContent = `${count.Ready} ready · ${count.Blocked} blocked · ${count.Passed} passed`;
  byId("roadmap-empty").hidden = !filter || count[filter] > 0;
  const groups = [];
  for (const [start, end, name] of ui.data.phases) {
    const members = ui.data.days.slice(start - 1, end);
    const shown = members.filter(({ readiness }) => !filter || readiness.state === filter);
    if (!shown.length) continue;
    const phase = element("section", undefined, "phase");
    const passed = members.filter((day) => day.status === "Passed").length;
    const title = element("h3", name);
    title.append(element("span", `${passed} / ${members.length} passed`));
    const tiles = element("div", undefined, "tiles");
    for (const { day, status, title, readiness } of shown) {
      const color = readiness.state === "Passed" ? "done" : readiness.state.toLowerCase();
      const button = element("button", pad(day), `tile ${color}`);
      const attempt = status === "Retry needed" || status === "In progress" ? ` · ${status}` : "";
      const label = `Day ${pad(day)} · ${title} · ${readiness.state}${attempt}`;
      button.type = "button";
      button.title = label;
      button.dataset.day = day;
      button.setAttribute("aria-label", label);
      button.setAttribute("aria-pressed", String(day === ui.selected));
      button.addEventListener("click", () => selectLesson(day, window.matchMedia("(max-width: 690px)").matches));
      tiles.append(button);
    }
    phase.append(title, tiles);
    groups.push(phase);
  }
  phases.replaceChildren(...groups);
  if (retained) phases.querySelector(`[data-day="${retained}"]`)?.focus({ preventScroll: true });
}

function renderHistory() {
  const rounds = ui.data.roundAttempts.map((attempt) => ({
    ...attempt,
    time: "—",
    block: `Day ${pad(attempt.day)} · Senior round`,
    activity: `${attempt.title} · ${attempt.status} · ${attempt.score}/12${attempt.variant === "—" ? "" : " · " + attempt.variant}`,
  }));
  const sessions = [...ui.data.sessions, ...rounds].reverse().sort((a, b) => b.date.localeCompare(a.date));
  byId("empty-log").hidden = sessions.length > 0;
  byId("history-wrap").hidden = sessions.length === 0;
  byId("history").replaceChildren(...sessions.map(({ date, time, minutes, block, activity, evidence, next,
                                                   blockState = "—", practice = "—", constraint = "—" }) => {
    const tr = element("tr");
    const when = element("td", datestr(date));
    if (time !== "—") when.append(element("small", time));
    const result = element("td", activity);
    if (blockState !== "—") result.append(element("small", blockState));
    if (practice !== "—") result.append(element("small", `Reported practice · ${practice}`));
    if (constraint !== "—") result.append(element("small", `Changed constraint · ${constraint}`));
    if (evidence !== "—") result.append(element("small", evidence));
    if (next !== "—") result.append(element("small", `Next: ${next}`));
    tr.append(when, element("td", block), result, element("td", minutes === "—" ? minutes : `${minutes} min`));
    return tr;
  }));
}

function renderSenior() {
  const { rounds } = ui.data;
  const filter = byId("round-filter");
  const pick = filter.value;
  const tracks = [...new Set(rounds.map((round) => round.track))];
  filter.replaceChildren(option("", "All tracks"), ...tracks.map((track) => option(track, track)));
  filter.value = pick;
  const passed = rounds.filter((round) => round.status === "Passed").length;
  byId("senior-summary").textContent = `${passed} / ${rounds.length} rounds passed · within existing lesson hours`;
  const container = byId("rounds");
  const expanded = new Set(Array.from(container.querySelectorAll("details[open]"), (node) => node.dataset.round));
  container.replaceChildren(...rounds.filter((round) => !pick || round.track === pick).map((round) => {
    const card = element("details", undefined, "round-card");
    card.dataset.round = round.id;
    card.id = "round-" + round.id;
    card.open = expanded.has(round.id);
    const top = element("summary");
    top.append(element("strong", round.title));
    const meta = element("small", undefined, "round-meta");
    meta.append(element("span", `Day ${pad(round.day)} · ${round.block} · ${round.minutes} min`),
      element("span", round.status, `round-state ${statuses[round.status] || "pending"}`));
    top.append(meta);
    const body = element("div", undefined, "round-body");
    body.append(element("p", `${datestr(round.planned)} · ${round.time} IST`, "small"),
      element("p", round.prompt), element("p", round.deliverable),
      element("p", round.competencies.join(" · "), "small"));
    if (round.latest) {
      body.append(element("p", `Last attempt · ${round.latest.score}/12 · ${round.latest.status}`, "small"));
    }
    const button = element("button", "Log attempt", "button secondary");
    button.type = "button";
    button.setAttribute("aria-label", `Log attempt for ${round.title}`);
    button.addEventListener("click", () => openEditor("round", round));
    body.append(button);
    card.append(top, body);
    return card;
  }));
}

function renderCompetency() {
  const skill = ui.data.harness.skills.find((item) => item.id === byId("competency-skill").value);
  byId("competency-criteria").textContent = skill
    ? skill.evidence + (skill.demonstrated ? " · Demonstrated (reported)" : "") : "";
  const links = byId("competency-lessons");
  links.replaceChildren(...(skill?.days ?? []).map((day) => {
    const link = element("a", "Day " + pad(day), "brief");
    link.href = "/lesson/" + pad(day);
    return link;
  }));
}

function renderTrial(attempt) {
  if (!attempt) return element("p", "Awaiting the second trial.", "small");
  const wrapper = element("div");
  const metrics = [
    attempt.minutes + " min", attempt.units + " accepted units", attempt.passed + "/" + attempt.total + " checks",
    attempt.interventions + " interventions", attempt.missed + " missed defects", attempt.rework + " min rework",
    attempt.explain + "/2 explanation",
  ];
  if (attempt.tokens !== "—") metrics.push(attempt.tokens + " tokens");
  if (attempt.cost !== "—") metrics.push("USD " + attempt.cost);
  wrapper.append(element("strong", attempt.mode + " · " + datestr(attempt.date)),
    element("p", metrics.join(" · "), "small"), element("p", attempt.evidence, "small"));
  return wrapper;
}

function renderHarness() {
  const { skills, attempts, pairs } = ui.data.harness;
  byId("skill-count").textContent = skills.filter((item) => item.demonstrated).length
    + " / " + skills.length + " competencies demonstrated (reported)";
  const picker = byId("competency-skill");
  const previous = picker.value;
  const groups = new Map();
  for (const skill of skills) {
    if (!groups.has(skill.group)) {
      const group = document.createElement("optgroup");
      group.label = skill.group;
      groups.set(skill.group, group);
    }
    groups.get(skill.group).append(option(skill.id, skill.priority + " · " + skill.name
      + (skill.demonstrated ? " · Demonstrated" : "")));
  }
  picker.replaceChildren(...groups.values());
  if (previous) picker.value = previous;
  renderCompetency();

  const names = new Map(skills.map((skill) => [skill.id, skill.name]));
  byId("competency-log").hidden = !attempts.length;
  byId("competency-history").replaceChildren(...Array.from(attempts).reverse().map((attempt) => {
    const entry = element("li");
    entry.append(element("strong", names.get(attempt.skill) + " · " + datestr(attempt.date)));
    for (const [key, label] of [["implement", "Implementation"], ["debug", "Debugging"], ["explain", "Explanation"]]) {
      if (attempt[key] !== "—") entry.append(element("p", label + " · " + attempt[key], "small"));
    }
    return entry;
  }));

  const results = byId("trial-results");
  results.replaceChildren(...pairs.map((pair) => {
    const card = element("details", undefined, "round-card");
    const title = pair.leverage === null ? "No comparable ratio yet" : pair.leverage.toFixed(2) + "× AI leverage";
    const summary = element("summary");
    summary.append(element("strong", pair.id + " · " + title));
    const details = element("div", undefined, "round-body");
    details.append(element("p", (pair.baseline ?? pair.assisted).rubric, "small"),
      renderTrial(pair.baseline), renderTrial(pair.assisted));
    card.append(summary, details);
    return card;
  }));

  for (const id of ["competency-form", "trial-form"]) {
    const date = byId(id).elements.date;
    date.max = ui.data.today;
    if (!date.value) date.value = ui.data.today;
  }
}

async function saveHarness(event, action) {
  event.preventDefault();
  const form = event.currentTarget;
  if (!ui.data) return;
  const submitButton = form.querySelector("button[type=submit]");
  const banner = byId("harness-notice");
  submitButton.disabled = true;
  const payload = Object.fromEntries(new FormData(form));
  if (action === "trial") {
    for (const name of ["minutes", "units", "passed", "total", "interventions", "missed", "rework", "tokens", "explain"]) {
      payload[name] = payload[name] === "" ? null : Number(payload[name]);
    }
  }
  payload.revision = ui.data.revision;
  try {
    const reply = await fetch("/api/" + action, {
      method: "POST",
      headers: { "Content-Type": "application/json", "X-TradingLab-Client": "dashboard" },
      body: JSON.stringify(payload),
    });
    const result = await reply.json();
    if (reply.status === 409) await readProgress();
    if (!reply.ok) throw new Error(result.error || "Could not save evidence.");
    form.reset();
    update(result);
    banner.textContent = action === "competency" ? "Competency evidence saved." : "Productivity trial saved.";
    banner.dataset.error = "false";
  } catch (error) {
    banner.textContent = error.message;
    banner.dataset.error = "true";
  } finally {
    banner.hidden = false;
    submitButton.disabled = false;
  }
}

function update(snapshot) {
  ui.data = snapshot;
  ui.selected ??= snapshot.nextDay ?? snapshot.days.at(-1).day;
  renderSummary();
  renderFocus();
  renderRoadmap();
  renderSenior();
  renderHarness();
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

function updateSessionBlock() {
  if (ui.mode !== "session") return;
  const day = ui.data.days[Number(byId("entry-day").value) - 1];
  const hour = day.hours.find((entry) => entry.block === byId("entry-block").value);
  const state = byId("entry-block-state");
  byId("block-state-field").hidden = !hour;
  state.disabled = !hour;
  state.value = hour?.state === "Finished" ? "Finished" : "In progress";
  const note = byId("resume-note");
  note.hidden = hour?.state !== "In progress" || hour.next === "—";
  note.textContent = note.hidden ? "" : `Resume from your note · ${hour.next}`;
}

function updatePracticeFields() {
  const session = ui.mode === "session";
  const practice = byId("entry-practice").value;
  const transfer = session && practice === "Independent transfer";
  byId("constraint-field").hidden = !transfer;
  byId("entry-constraint").disabled = !transfer;
  byId("entry-constraint").required = transfer;
  byId("entry-evidence").required = !session || Boolean(practice);
}

function updateFormLesson() {
  const day = ui.data.days[Number(byId("entry-day").value) - 1];
  byId("editor-lesson").textContent = `Day ${pad(day.day)} · ${day.title}`;
  if (ui.mode === "assessment") {
    const blockers = day.readiness.blockers.map((number) => `Day ${pad(number)}`).join(", ");
    byId("critical-description").textContent = blockers
      ? `You can record a retry. A lesson pass requires prior passes for ${blockers}.`
      : "A pass requires at least 9/12 and all critical checks.";
  }
  if (ui.mode === "session") {
    const blocks = byId("entry-block");
    blocks.replaceChildren(...day.hours.map((hour) => option(hour.block, `${hour.block} · ${hour.state} · ${hour.time} IST`)),
      option("Catch-up", "Catch-up or retry"));
    blocks.value = day.status === "Passed" ? "Catch-up" : (day.resume?.block ?? "Catch-up");
    updateSessionBlock();
  }
}

function openEditor(mode, round = null) {
  if (!ui.data) return notice("Load progress before adding an entry.", true);
  if (mode === "assessment" && !ui.data.roundAttempts.some((attempt) => attempt.day === ui.selected) && !ui.data.sessions.some(
    (session) => session.block.startsWith("Day " + pad(ui.selected) + " · ") && !session.block.endsWith(" · Assessment"),
  )) return notice("Log a study session for this lesson before marking it.", true);
  notice("");
  ui.mode = mode;
  ui.round = round;
  form.reset();
  const marking = mode !== "session";
  byId("editor-title").textContent = round ? round.title : marking ? "Mark a lesson" : "Log a study session";
  byId("save-entry").textContent = round ? "Save attempt" : marking ? "Save assessment" : "Save session";
  byId("entry-date").value = ui.data.today;
  byId("entry-date").max = ui.data.today;
  byId("entry-day").replaceChildren(...ui.data.days.map(({ day, title, status }) => {
    const node = option(day, `Day ${pad(day)} · ${title}`);
    node.disabled = marking && status === "Passed";
    return node;
  }));
  byId("entry-day").value = round?.day ?? ui.selected;
  byId("entry-day").disabled = Boolean(round);
  byId("entry-lesson-field").hidden = Boolean(round);
  byId("session-fields").hidden = marking;
  byId("round-fields").hidden = !round;
  const variants = round?.variants ?? [];
  byId("variant-field").hidden = variants.length === 0;
  byId("round-variant").replaceChildren(...variants.map((variant) => option(variant, variant)));
  byId("critical-description").textContent = round
    ? round.critical : "A pass requires at least 9/12 and all critical checks.";
  byId("assessment-fields").hidden = !marking;
  for (const field of byId("session-fields").querySelectorAll("input, textarea, select")) field.disabled = marking;
  byId("entry-block-state").replaceChildren(...ui.data.blockStates.map((state) => option(state, state)));
  byId("entry-practice").replaceChildren(option("", "No practice outcome"),
    ...ui.data.practiceOutcomes.map((outcome) => option(outcome, outcome)));
  updatePracticeFields();
  byId("evidence-label").querySelector("span").textContent = marking ? "Assessment evidence" : "Result or evidence";
  const rubric = round?.rubric ?? ui.data.rubric;
  byId("rubric-rows").replaceChildren(...(marking ? rubric.map((criterion, index) => {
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
  for (const id of ["save-entry", "close-editor", "cancel-editor"]) byId(id).disabled = true;
  byId("form-error").hidden = true;
  const day = Number(byId("entry-day").value);
  const data = { revision: ui.data.revision, day, date: byId("entry-date").value,
    evidence: byId("entry-evidence").value, next: byId("entry-next").value };
  if (ui.mode === "session") {
    const minutes = byId("entry-minutes").value;
    const block = byId("entry-block").value;
    const practice = byId("entry-practice").value;
    Object.assign(data, { block, activity: byId("entry-activity").value,
      minutes: minutes ? Number(minutes) : null, start: byId("entry-start").value, end: byId("entry-end").value,
      blockState: block === "Catch-up" ? "" : byId("entry-block-state").value, practice,
      constraint: practice === "Independent transfer" ? byId("entry-constraint").value : "" });
  } else {
    data.marks = Array.from(byId("rubric-rows").querySelectorAll("select"), (field) => Number(field.value));
    data.critical = byId("entry-critical").checked;
    if (ui.mode === "round") {
      const minutes = byId("round-minutes").value;
      Object.assign(data, { round: ui.round.id, variant: byId("round-variant").value, minutes: minutes ? Number(minutes) : null });
    }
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
    if (ui.mode === "round") {
      notice(`Round attempt saved · ${ui.round.title}`);
    } else {
      notice(ui.mode === "assessment"
        ? `Assessment saved · Day ${pad(day)} · ${selectedDay().status}` : `Session saved · Day ${pad(day)}`);
    }
  } catch (error) {
    byId("form-error").textContent = error.message;
    byId("form-error").hidden = false;
  } finally {
    for (const id of ["save-entry", "close-editor", "cancel-editor"]) byId(id).disabled = false;
    ui.loading = false;
  }
}

for (const id of ["log-top", "log-focus", "log-bottom"]) byId(id).addEventListener("click", () => openEditor("session"));
byId("mark-focus").addEventListener("click", () => openEditor("assessment"));
byId("next-ready").addEventListener("click", (event) => selectLesson(Number(event.currentTarget.dataset.day), true));
for (const id of ["close-editor", "cancel-editor"]) byId(id).addEventListener("click", () => dialog.close());
dialog.addEventListener("cancel", (event) => {
  if (ui.loading) event.preventDefault();
});
byId("entry-day").addEventListener("change", updateFormLesson);
byId("entry-block").addEventListener("change", updateSessionBlock);
byId("entry-practice").addEventListener("change", updatePracticeFields);
byId("round-filter").addEventListener("change", renderSenior);
byId("roadmap-filter").addEventListener("change", renderRoadmap);
byId("refresh").addEventListener("click", () => readProgress()
  .then(() => notice("Progress refreshed."))
  .catch((error) => notice(error.message, true)));
form.addEventListener("submit", submit);
byId("competency-skill").addEventListener("change", renderCompetency);
byId("competency-form").addEventListener("submit", (event) => saveHarness(event, "competency"));
byId("trial-form").addEventListener("submit", (event) => saveHarness(event, "trial"));
readProgress().catch((error) => notice(error.message, true));
