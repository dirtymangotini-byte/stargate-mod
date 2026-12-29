(function () {
  "use strict";
  var recipes = Array.isArray(window.CHEVRON_RECIPES) ? window.CHEVRON_RECIPES : [];
  var grid = document.getElementById("recipe-grid");
  var empty = document.getElementById("recipe-empty");
  var countEl = document.getElementById("recipe-count");
  var searchInput = document.getElementById("recipe-search");
  var filterButtons = Array.prototype.slice.call(document.querySelectorAll("#recipe-filters .filter"));
  var activeFilter = "All";
  var query = "";

  function esc(value) {
    return String(value == null ? "" : value)
      .replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;").replace(/'/g, "&#39;");
  }

  function cellHtml(cell) {
    if (!cell) {
      return '<div class="craft-cell empty" aria-hidden="true"></div>';
    }
    var label = esc(cell.label);
    if (cell.icon) {
      return '<div class="craft-cell" data-label="' + label + '" title="' + label + '">' +
        '<img src="' + esc(cell.icon) + '" alt="' + label + '" loading="lazy" width="34" height="34"></div>';
    }
    var short = esc(cell.label).replace(/^Any /, "");
    return '<div class="craft-cell" data-label="' + label + '" title="' + label + '">' +
      '<span class="fallback">' + short + "</span></div>";
  }

  function legendHtml(cells) {
    var seen = {};
    var out = [];
    cells.forEach(function (cell) {
      if (!cell || !cell.label || seen[cell.label]) { return; }
      seen[cell.label] = true;
      if (cell.icon) {
        out.push('<span class="ing-tag"><img src="' + esc(cell.icon) + '" alt="" width="16" height="16">' + esc(cell.label) + "</span>");
      } else {
        out.push('<span class="ing-tag vanilla">' + esc(cell.label) + "</span>");
      }
    });
    return out.length ? '<div class="ingredient-legend">' + out.join("") + "</div>" : "";
  }

  function kindLabel(r) {
    if (r.kind === "shaped") { return "Crafting table"; }
    if (r.kind === "shapeless") { return "Shapeless crafting"; }
    if (r.kind === "smelting") { return "Furnace (" + (r.time ? (r.time / 20) + " s" : "") + ")"; }
    if (r.kind === "blasting") { return "Blast furnace (" + (r.time ? (r.time / 20) + " s" : "") + ")"; }
    return "Recipe";
  }

  function bodyHtml(r) {
    if (r.kind === "shaped") {
      return '<div class="craft-grid">' + r.cells.map(cellHtml).join("") + "</div>";
    }
    if (r.kind === "shapeless") {
      return '<div class="shapeless-row">' + r.cells.map(cellHtml).join("") + "</div>";
    }
    if (r.kind === "smelting" || r.kind === "blasting") {
      var input = cellHtml(r.cells[0]);
      return '<div class="cooking-flow">' + input + '<span class="arrow" aria-hidden="true">&#8594;</span>' +
        (r.resultIcon
          ? '<div class="craft-cell" title="' + esc(r.resultName) + '"><img src="' + esc(r.resultIcon) + '" alt="' + esc(r.resultName) + '" width="34" height="34"></div>'
          : '<div class="craft-cell"><span class="fallback">' + esc(r.resultName) + "</span></div>") +
        "</div>";
    }
    return "";
  }

  function cardHtml(r) {
    var resultVisual = r.resultIcon
      ? '<img src="' + esc(r.resultIcon) + '" alt="' + esc(r.resultName) + '" width="44" height="44">'
      : '<span class="no-icon" aria-hidden="true">' + esc(r.resultName.charAt(0)) + "</span>";
    var count = r.resultCount && r.resultCount > 1 ? ' <span class="result-count">×' + esc(r.resultCount) + "</span>" : "";
    var note = "";
    if (r.kind === "smelting" || r.kind === "blasting") {
      note = '<div class="cooking-note">' + (r.xp != null ? "Gives " + esc(r.xp) + " XP. " : "") +
        "Input: " + esc(r.cells[0] ? r.cells[0].label : "") + "</div>";
    }
    return '<article class="recipe-card" data-category="' + esc(r.category) + '">' +
      '<div class="recipe-head">' + resultVisual +
      '<div class="recipe-title"><div class="meta">' + esc(r.category) + " · " + esc(kindLabel(r)) + "</div>" +
      "<h3>" + esc(r.resultName) + count + "</h3></div></div>" +
      '<div class="recipe-body">' + bodyHtml(r) + "</div>" + note +
      legendHtml(r.cells) +
      "</article>";
  }

  function matches(r) {
    if (activeFilter !== "All" && r.category !== activeFilter) { return false; }
    if (!query) { return true; }
    var hay = [r.resultName, r.category, r.file, r.resultRaw].concat(
      r.cells.map(function (c) { return c ? c.label + " " + c.raw : ""; })
    ).join(" ").toLowerCase();
    return query.split(/\s+/).every(function (part) { return hay.indexOf(part) !== -1; });
  }

  function render() {
    var visible = recipes.filter(matches);
    grid.innerHTML = visible.map(cardHtml).join("");
    if (empty) { empty.hidden = visible.length !== 0; }
    if (countEl) {
      var label = visible.length === recipes.length ? "Showing all " + recipes.length : "Showing " + visible.length + " of " + recipes.length;
      countEl.textContent = label + " recipes" + (activeFilter !== "All" ? " in " + activeFilter : "") + (query ? ' for "' + query + '"' : "") + ".";
    }
  }

  filterButtons.forEach(function (btn) {
    btn.addEventListener("click", function () {
      activeFilter = btn.getAttribute("data-filter") || "All";
      filterButtons.forEach(function (b) { b.classList.toggle("active", b === btn); });
      render();
    });
  });

  if (searchInput) {
    searchInput.addEventListener("input", function () {
      query = searchInput.value.trim().toLowerCase();
      render();
    });
  }

  if (grid) { render(); }

  // Highlight the nav link of the section in view.
  var navLinks = Array.prototype.slice.call(document.querySelectorAll(".nav nav a"));
  var sections = navLinks.map(function (a) { return document.querySelector(a.getAttribute("href")); }).filter(Boolean);
  if ("IntersectionObserver" in window && sections.length) {
    var observer = new IntersectionObserver(function (entries) {
      entries.forEach(function (entry) {
        if (!entry.isIntersecting) { return; }
        navLinks.forEach(function (a) {
          var on = a.getAttribute("href") === "#" + entry.target.id;
          a.style.color = on ? "var(--amber-2)" : "";
        });
      });
    }, { rootMargin: "-45% 0px -50% 0px" });
    sections.forEach(function (s) { observer.observe(s); });
  }
})();
