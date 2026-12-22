
// EduNova Student FAQ Chatbot

document.addEventListener("DOMContentLoaded", function () {

    // Create chatbot button
    const chatButton = document.createElement("button");
    chatButton.id = "edunovaChatButton";
    chatButton.innerHTML = "💬 Ask EduNova";

    chatButton.style.cssText = `
        position: fixed;
        bottom: 25px;
        right: 25px;
        background: #1769aa;
        color: white;
        border: none;
        padding: 15px 22px;
        border-radius: 30px;
        font-size: 16px;
        cursor: pointer;
        z-index: 9999;
        box-shadow: 0 4px 15px #0003;
    `;

    document.body.appendChild(chatButton);

    // Create chatbot window
    const chatWindow = document.createElement("div");
    chatWindow.id = "edunovaChatWindow";

    chatWindow.style.cssText = `
        display: none;
        position: fixed;
        bottom: 90px;
        right: 25px;
        width: 340px;
        max-width: calc(100vw - 30px);
        height: 450px;
        max-height: calc(100vh - 120px);
        background: white;
        border-radius: 15px;
        box-shadow: 0 5px 25px #0003;
        z-index: 9998;
        overflow: hidden;
        font-family: Arial, sans-serif;
    `;

    chatWindow.innerHTML = `
        <div style="
            background:#123b68;
            color:white;
            padding:15px;
            display:flex;
            justify-content:space-between;
            align-items:center;">
            <strong>EduNova Assistant</strong>
            <button id="closeChat"
                style="background:none;color:white;border:none;font-size:22px;cursor:pointer;">
                ×
            </button>
        </div>

        <div id="chatMessages" style="
            height:320px;
            overflow-y:auto;
            padding:12px;
            background:#f4f7fb;">
            <div style="
                background:white;
                padding:12px;
                border-radius:10px;
                margin-bottom:10px;">
                Hello! Welcome to EduNova. How can I help you today?
            </div>
        </div>

        <form id="chatForm" style="
            display:flex;
            padding:10px;
            gap:6px;
            border-top:1px solid #ddd;">
            <input id="chatInput"
                type="text"
                placeholder="Ask your college question..."
                required
                style="flex:1;min-width:0;padding:10px;border:1px solid #ccc;border-radius:8px;">

            <button type="submit"
                style="background:#1769aa;color:white;border:none;padding:10px 14px;border-radius:8px;cursor:pointer;">
                Send
            </button>
        </form>
    `;

    document.body.appendChild(chatWindow);

    // Open and close chatbot
    chatButton.addEventListener("click", function () {
        chatWindow.style.display = "block";
    });

    document.getElementById("closeChat").addEventListener("click", function () {
        chatWindow.style.display = "none";
    });

    const chatForm = document.getElementById("chatForm");
    const chatInput = document.getElementById("chatInput");
    const chatMessages = document.getElementById("chatMessages");

    // Display messages
    function addMessage(message, sender) {
        const messageDiv = document.createElement("div");

        messageDiv.style.cssText = `
            background:${sender === "user" ? "#dcecff" : "white"};
            padding:12px;
            border-radius:10px;
            margin-bottom:10px;
            max-width:90%;
            margin-left:${sender === "user" ? "auto" : "0"};
            white-space:pre-wrap;
            overflow-wrap:anywhere;
        `;

        messageDiv.textContent = message;
        chatMessages.appendChild(messageDiv);
        chatMessages.scrollTop = chatMessages.scrollHeight;

        return messageDiv;
    }

    // Send question to Spring Boot backend
    chatForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const message = chatInput.value.trim();

        if (!message) return;

        addMessage(message, "user");
        chatInput.value = "";

        const loadingMessage = addMessage("EduNova is thinking...", "bot");

        try {
            const response = await fetch("/api/chatbot/ask", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    message: message
                })
            });

            const data = await response.json();

            if (!response.ok) {
                throw new Error(data.message || "Server error");
            }

            loadingMessage.textContent =
                data.answer || "Sorry, no answer was received.";

        } catch (error) {
            loadingMessage.textContent =
                "Unable to connect to EduNova. Please try again.";
            console.error("Chatbot error:", error);
        }
    });

    // Open chatbot and send a suggested question
    window.askEduNova = function (question) {
        chatWindow.style.display = "block";
        chatInput.value = question;
        chatForm.requestSubmit();
    };

    // Start Chatting button on homepage
    window.startEduNovaChat = function () {
        chatWindow.style.display = "block";
        chatInput.focus();
    };

    // Handle a suggested question saved by homepage
    const suggestedQuestion =
        sessionStorage.getItem("edunovaSuggestedQuestion");

    if (suggestedQuestion) {
        sessionStorage.removeItem("edunovaSuggestedQuestion");
        window.askEduNova(suggestedQuestion);
    }

});
