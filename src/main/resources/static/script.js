/**
 * AI Assistant Chatbot — Frontend JavaScript
 * Handles chat logic, auto-suggest, voice I/O, theme toggle, and export.
 */

// ============================================
// Configuration
// ============================================
const API_BASE = '';  // Same origin
const USERNAME = 'Guest';
let ttsEnabled = false;
let suggestTimeout = null;

// ============================================
// DOM Elements
// ============================================
const chatArea = document.getElementById('chatArea');
const messageInput = document.getElementById('messageInput');
const sendBtn = document.getElementById('sendBtn');
const typingIndicator = document.getElementById('typingIndicator');
const welcomeMessage = document.getElementById('welcomeMessage');
const themeToggle = document.getElementById('themeToggle');
const ttsToggle = document.getElementById('ttsToggle');
const voiceBtn = document.getElementById('voiceBtn');
const searchBtn = document.getElementById('searchBtn');
const searchOverlay = document.getElementById('searchOverlay');
const searchInput = document.getElementById('searchInput');
const searchResults = document.getElementById('searchResults');
const exportBtn = document.getElementById('exportBtn');
const suggestDropdown = document.getElementById('suggestDropdown');
const toastContainer = document.getElementById('toastContainer');

// ============================================
// Chat History (local)
// ============================================
let chatMessages = [];

// ============================================
// Initialize
// ============================================
document.addEventListener('DOMContentLoaded', () => {
    loadTheme();
    setupEventListeners();
    autoResizeTextarea();
});

// ============================================
// Event Listeners
// ============================================
function setupEventListeners() {
    // Send message
    sendBtn.addEventListener('click', handleSend);
    messageInput.addEventListener('keydown', (e) => {
        if (e.key === 'Enter' && !e.shiftKey) {
            e.preventDefault();
            handleSend();
        }
    });

    // Auto-suggest
    messageInput.addEventListener('input', () => {
        autoResizeTextarea();
        handleAutoSuggest();
    });

    // Theme toggle
    themeToggle.addEventListener('click', toggleTheme);

    // TTS toggle
    ttsToggle.addEventListener('click', toggleTTS);

    // Voice input
    voiceBtn.addEventListener('click', startVoiceInput);

    // Search
    searchBtn.addEventListener('click', () => {
        searchOverlay.classList.toggle('visible');
        if (searchOverlay.classList.contains('visible')) {
            searchInput.focus();
        }
    });
    searchOverlay.addEventListener('click', (e) => {
        if (e.target === searchOverlay) {
            searchOverlay.classList.remove('visible');
        }
    });
    searchInput.addEventListener('input', handleSearch);

    // Export
    exportBtn.addEventListener('click', exportChat);

    // Close suggest on click outside
    document.addEventListener('click', (e) => {
        if (!e.target.closest('.input-wrapper')) {
            suggestDropdown.classList.remove('visible');
        }
    });
}

// ============================================
// Send Message
// ============================================
async function handleSend() {
    const message = messageInput.value.trim();
    if (!message) return;

    // Hide welcome message
    if (welcomeMessage) {
        welcomeMessage.style.display = 'none';
    }

    // Add user message
    addMessage('user', message);
    messageInput.value = '';
    autoResizeTextarea();
    suggestDropdown.classList.remove('visible');

    // Show typing indicator
    showTyping();

    try {
        const response = await fetch(`${API_BASE}/api/chat`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username: USERNAME, message: message })
        });

        const data = await response.json();
        hideTyping();

        // Show correction notice if applicable
        const correction = data.corrected;

        // Add bot response
        addMessage('bot', data.response, {
            sentiment: data.sentiment,
            confidence: data.confidence,
            intent: data.intent,
            correction: correction
        });

        // Text-to-speech
        if (ttsEnabled) {
            speak(data.response);
        }

        // Store in local history
        chatMessages.push({
            user: message,
            bot: data.response,
            sentiment: data.sentiment,
            intent: data.intent,
            time: new Date().toLocaleTimeString()
        });

    } catch (error) {
        hideTyping();
        addMessage('bot', 'Sorry, I\'m having trouble connecting to the server. Please make sure the Spring Boot application is running on port 8080. 🔌', {});
        console.error('Chat error:', error);
    }
}

// ============================================
// Quick Message (from welcome buttons)
// ============================================
function sendQuickMessage(message) {
    messageInput.value = message;
    handleSend();
}

// ============================================
// Add Message to Chat
// ============================================
function addMessage(type, text, meta = {}) {
    const messageDiv = document.createElement('div');
    messageDiv.className = `message ${type}`;

    const avatar = type === 'user' ? '😊' : '🤖';
    const time = new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });

    // Format text: convert **bold** and \n to HTML
    let formattedText = text
        .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
        .replace(/\n/g, '<br>')
        .replace(/• /g, '&bull; ');

    let metaHTML = `<span>${time}</span>`;

    if (type === 'bot' && meta) {
        if (meta.sentiment) {
            const sentimentEmoji = meta.sentiment === 'positive' ? '😊' :
                                   meta.sentiment === 'negative' ? '😟' : '😐';
            metaHTML += `<span class="sentiment-badge ${meta.sentiment}">${sentimentEmoji} ${meta.sentiment}</span>`;
        }
        if (meta.confidence !== undefined && meta.confidence > 0) {
            metaHTML += `<span class="confidence-badge">${meta.confidence}% match</span>`;
        }
    }

    let correctionHTML = '';
    if (meta && meta.correction) {
        correctionHTML = `<div class="correction-notice">✨ Auto-corrected: "${meta.correction}"</div>`;
    }

    messageDiv.innerHTML = `
        <div class="message-avatar">${avatar}</div>
        <div class="message-content">
            ${correctionHTML}
            <div class="message-bubble">${formattedText}</div>
            <div class="message-meta">${metaHTML}</div>
        </div>
    `;

    // Insert before typing indicator
    chatArea.insertBefore(messageDiv, typingIndicator);
    scrollToBottom();
}

// ============================================
// Typing Indicator
// ============================================
function showTyping() {
    typingIndicator.classList.add('visible');
    scrollToBottom();
}

function hideTyping() {
    typingIndicator.classList.remove('visible');
}

// ============================================
// Auto-Scroll
// ============================================
function scrollToBottom() {
    setTimeout(() => {
        chatArea.scrollTop = chatArea.scrollHeight;
    }, 50);
}

// ============================================
// Auto-Resize Textarea
// ============================================
function autoResizeTextarea() {
    messageInput.style.height = 'auto';
    messageInput.style.height = Math.min(messageInput.scrollHeight, 100) + 'px';
}

// ============================================
// Auto-Suggest
// ============================================
async function handleAutoSuggest() {
    const query = messageInput.value.trim();

    if (suggestTimeout) clearTimeout(suggestTimeout);

    if (query.length < 2) {
        suggestDropdown.classList.remove('visible');
        return;
    }

    // Debounce: wait 300ms after user stops typing
    suggestTimeout = setTimeout(async () => {
        try {
            const response = await fetch(`${API_BASE}/api/chat/suggest?q=${encodeURIComponent(query)}`);
            const suggestions = await response.json();

            if (suggestions.length > 0) {
                suggestDropdown.innerHTML = suggestions.map(s =>
                    `<div class="suggest-item" onclick="selectSuggestion('${s.replace(/'/g, "\\'")}')">${s}</div>`
                ).join('');
                suggestDropdown.classList.add('visible');
            } else {
                suggestDropdown.classList.remove('visible');
            }
        } catch (e) {
            suggestDropdown.classList.remove('visible');
        }
    }, 300);
}

function selectSuggestion(text) {
    messageInput.value = text;
    suggestDropdown.classList.remove('visible');
    messageInput.focus();
}

// ============================================
// Theme Toggle
// ============================================
function toggleTheme() {
    const html = document.documentElement;
    const currentTheme = html.getAttribute('data-theme');
    const newTheme = currentTheme === 'dark' ? 'light' : 'dark';

    html.setAttribute('data-theme', newTheme);
    themeToggle.textContent = newTheme === 'dark' ? '🌙' : '☀️';
    localStorage.setItem('chatbot-theme', newTheme);
}

function loadTheme() {
    const savedTheme = localStorage.getItem('chatbot-theme') || 'dark';
    document.documentElement.setAttribute('data-theme', savedTheme);
    if (themeToggle) {
        themeToggle.textContent = savedTheme === 'dark' ? '🌙' : '☀️';
    }
}

// ============================================
// Text-to-Speech
// ============================================
function toggleTTS() {
    ttsEnabled = !ttsEnabled;
    ttsToggle.classList.toggle('active', ttsEnabled);
    showToast(ttsEnabled ? 'Voice output enabled 🔊' : 'Voice output disabled 🔇', 'info');
}

function speak(text) {
    if (!('speechSynthesis' in window)) return;

    // Clean markdown
    const cleanText = text
        .replace(/\*\*(.*?)\*\*/g, '$1')
        .replace(/[•🤖😊🌟💪🤔😊📄💡❓☕🎯🧠]/g, '')
        .replace(/\n/g, '. ');

    const utterance = new SpeechSynthesisUtterance(cleanText);
    utterance.rate = 0.95;
    utterance.pitch = 1;
    utterance.lang = 'en-US';

    speechSynthesis.cancel();
    speechSynthesis.speak(utterance);
}

// ============================================
// Voice Input (Speech Recognition)
// ============================================
function startVoiceInput() {
    if (!('webkitSpeechRecognition' in window) && !('SpeechRecognition' in window)) {
        showToast('Voice input is not supported in your browser. Try Chrome!', 'error');
        return;
    }

    const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
    const recognition = new SpeechRecognition();

    recognition.lang = 'en-US';
    recognition.interimResults = false;
    recognition.maxAlternatives = 1;

    voiceBtn.classList.add('voice-active');
    showToast('Listening... Speak now 🎤', 'info');

    recognition.start();

    recognition.onresult = (event) => {
        const transcript = event.results[0][0].transcript;
        messageInput.value = transcript;
        autoResizeTextarea();
        voiceBtn.classList.remove('voice-active');
    };

    recognition.onerror = (event) => {
        voiceBtn.classList.remove('voice-active');
        if (event.error !== 'no-speech') {
            showToast('Voice input error. Please try again.', 'error');
        }
    };

    recognition.onend = () => {
        voiceBtn.classList.remove('voice-active');
    };
}

// ============================================
// Search Chat History
// ============================================
async function handleSearch() {
    const keyword = searchInput.value.trim();

    if (keyword.length < 2) {
        searchResults.innerHTML = '';
        return;
    }

    try {
        const response = await fetch(`${API_BASE}/api/chat/history/search?username=${USERNAME}&keyword=${encodeURIComponent(keyword)}`);
        const results = await response.json();

        if (results.length > 0) {
            searchResults.innerHTML = results.map(item => `
                <div class="search-result-item">
                    <div class="result-message">😊 ${escapeHtml(item.message)}</div>
                    <div class="result-response">🤖 ${escapeHtml(item.response).substring(0, 100)}...</div>
                </div>
            `).join('');
        } else {
            searchResults.innerHTML = '<div class="empty-state"><p>No results found</p></div>';
        }
    } catch (e) {
        searchResults.innerHTML = '<div class="empty-state"><p>Search unavailable</p></div>';
    }
}

// ============================================
// Export Chat to PDF (Print-friendly)
// ============================================
function exportChat() {
    if (chatMessages.length === 0) {
        showToast('No chat messages to export', 'error');
        return;
    }

    let content = `
        <html>
        <head>
            <title>Chat Export - AI Assistant</title>
            <style>
                body { font-family: 'Segoe UI', Arial, sans-serif; padding: 40px; max-width: 700px; margin: 0 auto; color: #333; }
                h1 { color: #6366f1; border-bottom: 2px solid #6366f1; padding-bottom: 10px; }
                .msg { margin: 16px 0; padding: 12px; border-radius: 8px; }
                .user-msg { background: #f1f5f9; border-left: 4px solid #6366f1; }
                .bot-msg { background: #fafafa; border-left: 4px solid #10b981; }
                .label { font-weight: 600; font-size: 12px; text-transform: uppercase; color: #64748b; margin-bottom: 4px; }
                .time { color: #94a3b8; font-size: 12px; }
                .meta { margin-top: 4px; font-size: 11px; color: #94a3b8; }
            </style>
        </head>
        <body>
            <h1>🤖 AI Assistant — Chat Export</h1>
            <p>Exported on: ${new Date().toLocaleString()}</p>
            <hr>
    `;

    chatMessages.forEach((msg) => {
        content += `
            <div class="msg user-msg">
                <div class="label">😊 You</div>
                <div>${escapeHtml(msg.user)}</div>
                <div class="time">${msg.time}</div>
            </div>
            <div class="msg bot-msg">
                <div class="label">🤖 AI Assistant</div>
                <div>${escapeHtml(msg.bot).replace(/\n/g, '<br>')}</div>
                <div class="meta">Intent: ${msg.intent || 'N/A'} • Sentiment: ${msg.sentiment || 'N/A'}</div>
            </div>
        `;
    });

    content += '</body></html>';

    const printWindow = window.open('', '_blank');
    printWindow.document.write(content);
    printWindow.document.close();
    printWindow.print();

    showToast('Chat exported! Use Print > Save as PDF 📥', 'success');
}

// ============================================
// Toast Notifications
// ============================================
function showToast(message, type = 'info') {
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    toast.textContent = message;
    toastContainer.appendChild(toast);

    setTimeout(() => {
        toast.style.opacity = '0';
        toast.style.transform = 'translateX(100%)';
        toast.style.transition = 'all 0.3s ease';
        setTimeout(() => toast.remove(), 300);
    }, 3000);
}

// ============================================
// Utility: Escape HTML
// ============================================
function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}
