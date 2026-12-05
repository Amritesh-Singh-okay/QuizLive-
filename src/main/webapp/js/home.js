(() => {
    'use strict';

    const context = document.querySelector('.home').dataset.context;
    const byId = id => document.getElementById(id);
    const count = byId('practice-count');
    const topic = byId('practice-topic');
    const prompt = byId('practice-prompt');
    const options = byId('practice-options');
    const feedback = byId('practice-feedback');
    const action = byId('practice-action');
    let round = [];
    let position = 0;
    let score = 0;

    async function getData(path, init) {
        const response = await fetch(context + path, init);
        if (!response.ok) throw new Error('Request failed');
        const body = await response.json();
        if (!body.success) throw new Error('Request failed');
        return body.data;
    }

    function offerAction(label, handler) {
        action.textContent = label;
        action.onclick = handler;
        action.hidden = false;
    }

    function showQuestion(moveFocus) {
        const question = round[position];
        topic.textContent = question.topic;
        prompt.textContent = question.text;
        count.textContent = (position + 1) + ' / ' + round.length;
        feedback.textContent = '';
        action.hidden = true;
        options.replaceChildren();
        question.options.forEach((label, index) => {
            const letter = 'ABCD'[index];
            const button = document.createElement('button');
            button.type = 'button';
            button.value = letter;
            button.className = 'practice-option';
            const key = document.createElement('span');
            key.textContent = letter;
            button.append(key, document.createTextNode(label));
            button.addEventListener('click', () => checkAnswer(question.id, letter));
            options.append(button);
        });
        if (moveFocus) prompt.focus();
    }

    async function checkAnswer(id, choice) {
        const buttons = [...options.querySelectorAll('button')];
        buttons.forEach(button => { button.disabled = true; });
        feedback.textContent = 'Checking your answer…';
        try {
            const result = await getData('/api/practice', {
                method: 'POST', body: new URLSearchParams({ id, choice })
            });
            if (result.correct) score++;
            for (const button of buttons) {
                if (button.value === result.answer) button.classList.add('is-correct');
                else if (button.value === choice) button.classList.add('is-incorrect');
            }
            feedback.textContent = (result.correct ? 'Correct. ' : 'The answer is ' + result.answer + '. ') + result.explanation;
            const last = position === round.length - 1;
            offerAction(last ? 'See my score' : 'Next question', () => {
                if (last) {
                    options.replaceChildren();
                    topic.textContent = 'Round complete';
                    prompt.textContent = score + ' of ' + round.length + ' correct';
                    feedback.textContent = 'Play again or choose a timed quiz from the catalog.';
                    offerAction('Play again', () => startRound(true));
                    prompt.focus();
                } else {
                    position++;
                    showQuestion(true);
                }
            });
            action.focus({ preventScroll: true });
        } catch {
            feedback.textContent = 'Your answer could not be checked. Choose an option to retry.';
            buttons.forEach(button => { button.disabled = false; });
            buttons.find(button => button.value === choice).focus();
        }
    }

    async function startRound(moveFocus) {
        action.hidden = true;
        try {
            round = await getData('/api/practice');
            position = 0;
            score = 0;
            showQuestion(moveFocus);
        } catch {
            count.textContent = '';
            topic.textContent = '';
            options.replaceChildren();
            prompt.textContent = 'Practice is unavailable';
            feedback.textContent = 'Try loading the round again.';
            offerAction('Reload practice', () => startRound(true));
        }
    }

    function quizCard(quiz) {
        const card = byId('catalog-card').content.cloneNode(true);
        const seconds = quiz.durationSeconds;
        const time = [Math.floor(seconds / 60) ? Math.floor(seconds / 60) + ' min' : '',
                      seconds % 60 ? seconds % 60 + ' sec' : ''].filter(Boolean).join(' ');
        card.querySelector('.catalog-meta').textContent = [time, quiz.creatorName].filter(Boolean).join(' · ');
        card.querySelector('h3').textContent = quiz.title;
        card.querySelector('.catalog-description').textContent = quiz.description || '';
        const query = '?quizId=' + encodeURIComponent(quiz.id);
        card.querySelector('.catalog-join').href = context + '/participant/take-quiz.jsp' + query;
        card.querySelector('.catalog-board').href = context + '/leaderboard.jsp' + query;
        return card;
    }

    async function loadCatalog() {
        const grid = byId('home-quizzes-grid');
        const state = byId('catalog-state');
        const retry = byId('catalog-retry');
        retry.hidden = true;
        state.textContent = 'Loading available quizzes…';
        try {
            const quizzes = await getData('/api/quizzes');
            grid.replaceChildren(...quizzes.map(quizCard));
            state.textContent = quizzes.length ? '' : 'There are no public quizzes open yet.';
        } catch {
            state.textContent = 'The quiz catalog could not be loaded.';
            retry.hidden = false;
        }
    }

    byId('catalog-retry').addEventListener('click', loadCatalog);
    startRound(false);
    loadCatalog();
})();
