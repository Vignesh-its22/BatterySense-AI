document.addEventListener("DOMContentLoaded", () => {
  // Mobile navigation toggle
  const navToggle = document.getElementById("navToggle");
  const navLinks = document.getElementById("navLinks");

  if (navToggle && navLinks) {
    navToggle.addEventListener("click", () => {
      const expanded = navToggle.getAttribute("aria-expanded") === "true";
      navToggle.setAttribute("aria-expanded", String(!expanded));
      navLinks.classList.toggle("open");
    });

    navLinks.querySelectorAll("a").forEach((link) => {
      link.addEventListener("click", () => {
        navLinks.classList.remove("open");
        navToggle.setAttribute("aria-expanded", "false");
      });
    });
  }

  // Interactive simulated telemetry preview (matches PowerAnalyzer & WekaPowerClassifier states)
  const presets = {
    normal: {
      voltage: "5.000 V",
      current: "1.00000 A",
      power: "5.000 W",
      temperature: "30.00 °C",
      status: "NORMAL",
      badgeClass: "status-dot",
    },
    high: {
      voltage: "5.000 V",
      current: "1.80000 A",
      power: "9.000 W",
      temperature: "35.00 °C",
      status: "HIGH_POWER",
      badgeClass: "status-dot warn",
    },
    low: {
      voltage: "5.000 V",
      current: "0.15000 A",
      power: "0.750 W",
      temperature: "28.00 °C",
      status: "LOW_POWER",
      badgeClass: "status-dot warn",
    },
    temp: {
      voltage: "5.000 V",
      current: "1.00000 A",
      power: "5.000 W",
      temperature: "43.00 °C",
      status: "TEMPERATURE_ALERT",
      badgeClass: "status-dot alert",
    },
  };

  const simVoltage = document.getElementById("simVoltage");
  const simCurrent = document.getElementById("simCurrent");
  const simPower = document.getElementById("simPower");
  const simTemp = document.getElementById("simTemp");
  const previewBadge = document.getElementById("previewStatusBadge");

  document.querySelectorAll(".chip[data-preset]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const data = presets[btn.dataset.preset];
      if (!data) return;

      document.querySelectorAll(".chip[data-preset]").forEach((b) => b.classList.remove("active"));
      btn.classList.add("active");

      simVoltage.textContent = data.voltage;
      simCurrent.textContent = data.current;
      simPower.textContent = data.power;
      simTemp.textContent = data.temperature;
      previewBadge.textContent = data.status;
      previewBadge.className = data.badgeClass;
    });
  });

  // Copy buttons for setup commands
  document.querySelectorAll(".copy-btn").forEach((button) => {
    button.addEventListener("click", async () => {
      const text = button.getAttribute("data-copy");
      if (!text) return;

      try {
        await navigator.clipboard.writeText(text);
        const original = button.textContent;
        button.textContent = "Copied!";
        setTimeout(() => {
          button.textContent = original;
        }, 1500);
      } catch {
        button.textContent = "Copy failed";
      }
    });
  });

  // Screenshot lightbox
  const dashboardImg = document.getElementById("dashboardImg");
  const lightbox = document.getElementById("lightbox");
  const lightboxClose = document.getElementById("lightboxClose");

  if (dashboardImg && lightbox && lightboxClose) {
    dashboardImg.addEventListener("click", () => {
      lightbox.classList.add("open");
      lightbox.setAttribute("aria-hidden", "false");
    });

    const closeLightbox = () => {
      lightbox.classList.remove("open");
      lightbox.setAttribute("aria-hidden", "true");
    };

    lightboxClose.addEventListener("click", closeLightbox);
    lightbox.addEventListener("click", (e) => {
      if (e.target === lightbox) closeLightbox();
    });
    document.addEventListener("keydown", (e) => {
      if (e.key === "Escape") closeLightbox();
    });
  }
});
