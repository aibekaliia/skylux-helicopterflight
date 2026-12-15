(function () {
    var toggle = document.getElementById('chat-toggle');
    var box = document.getElementById('chat-box');
    if (!toggle || !box) { return; }
    var list = document.getElementById('chat-messages');
    var form = document.getElementById('chat-form');
    var input = document.getElementById('chat-input');
    var history = [];
    var opened = false;

    input.placeholder = box.dataset.placeholder || '';

    function addMessage(text, who) {
        var div = document.createElement('div');
        div.className = 'msg ' + who;
        div.textContent = text;           // textContent: safe, no HTML injection
        list.appendChild(div);
        list.scrollTop = list.scrollHeight;
        return div;
    }

    toggle.addEventListener('click', function () {
        box.hidden = !box.hidden;
        if (!box.hidden && !opened) {
            opened = true;
            addMessage(box.dataset.hello || '', 'bot');
        }
        if (!box.hidden) { input.focus(); }
    });

    form.addEventListener('submit', function (event) {
        event.preventDefault();
        var text = input.value.trim();
        if (!text) { return; }
        input.value = '';
        addMessage(text, 'user');
        history.push({ role: 'user', content: text });
        var waiting = addMessage('...', 'bot');

        fetch('/api/chat', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ messages: history.slice(-8) })
        })
            .then(function (response) { return response.json(); })
            .then(function (data) {
                waiting.textContent = data.answer;
                history.push({ role: 'assistant', content: data.answer });
            })
            .catch(function () {
                waiting.textContent = 'Error. Please try again.';
                history.pop();
            });
    });
})();
