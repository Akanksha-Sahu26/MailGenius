function getEmailContent() {
  const selectors = [
    ".h7",
    ".a3s.aiL",
    ".gmail_quote",
    '[role="presentation"]',
  ];

  for (const selector of selectors) {
    const contentElement = document.querySelector(selector);
    if (contentElement) {
      console.log("Email content found using selector:", selector);
      return contentElement.innerText;
    }
  }
  return "";
}

function findComposeToolbar() {
  const selectors = [".btC", ".aDh", ".gU.Up", '[role="dialog"]'];

  for (const selector of selectors) {
    const toolbar = document.querySelector(selector);
    if (toolbar) {
      console.log("Compose toolbar found using selector:", selector);
      return toolbar;
    }
  }
  return null;
}

function createAIButton() {
  const button = document.createElement("button"); // changed to button
  button.className = "T-I J-J5-Ji aoO T-I-atl L3";
  button.style.marginLeft = "8px";
  button.innerText = "AI Reply";
  button.type = "button";
  return button;
}

function injectButton() {
  const existingButton = document.querySelector(".ai-reply-button");
  if (existingButton) {
    existingButton.remove();
  }

  const toolbar = findComposeToolbar();
  if (!toolbar) {
    console.log("Toolbar not found");
    return;
  }

  console.log("Toolbar found");

  const button = createAIButton();
  button.classList.add("ai-reply-button");

  button.addEventListener("click", async () => {
    try {
      button.innerText = "Generating...";
      button.disabled = true;

      const emailContent = getEmailContent();

      const response = await fetch("http://localhost:8080/api/email/generate", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          emailContent: emailContent,
          tone: "professional",
        }),
      });

      if (!response.ok) {
        throw new Error("Network response was not ok");
      }

      const generatedReply = await response.text();

      const composeBox = document.querySelector(
        '[role="textbox"][g_editable="true"]',
      );

      if (composeBox) {
        composeBox.focus();
        document.execCommand("insertText", false, generatedReply);
      }

      button.innerText = "AI Reply";
      button.disabled = false;
    } catch (error) {
      console.error("Error generating reply:", error);
      button.innerText = "AI Reply";
      button.disabled = false;
      alert("Failed to generate reply. Please check backend.");
    }
  });

  toolbar.insertBefore(button, toolbar.firstChild);
}

const observer = new MutationObserver((mutations) => {
  for (const mutation of mutations) {
    const addedNodes = Array.from(mutation.addedNodes);

    const hasComposeElement = addedNodes.some(
      (node) =>
        node.nodeType === Node.ELEMENT_NODE &&
        (node.matches('.aDh, .btC, [role="dialog"]') ||
          node.querySelector('.aDh, .btC, [role="dialog"]')),
    );

    if (hasComposeElement) {
      console.log("Compose window detected!");
      setTimeout(injectButton, 500);
    }
  }
});

observer.observe(document.body, { childList: true, subtree: true });
