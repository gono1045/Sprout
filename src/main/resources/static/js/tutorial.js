'use strict';

// ========== スタイル注入 ==========
(function () {
  var s = document.createElement('style');
  s.textContent = [
    '@keyframes tutorialFloatUp{0%{opacity:1;transform:translateX(-50%) translateY(0)}100%{opacity:0;transform:translateX(-50%) translateY(-36px)}}',
    '@keyframes tutPulse{0%,100%{outline:3px solid transparent;outline-offset:3px}50%{outline:3px solid rgba(255,255,255,0.9);outline-offset:3px}}',
    '.tutorial-spotlight{position:relative!important;z-index:9050!important;',
    'box-shadow:0 0 0 9999px rgba(0,0,0,0.65)!important;border-radius:8px;',
    'animation:tutPulse 0.5s ease-in-out 3;}',
    '.tutorial-spotlight-inner{position:relative!important;z-index:9050!important;',
    'animation:tutPulse 0.5s ease-in-out 3;}',
    '.tutorial-spotlight-floating{z-index:9050!important;',
    'box-shadow:0 0 0 9999px rgba(0,0,0,0.65)!important;border-radius:8px;',
    'animation:tutPulse 0.5s ease-in-out 3;}'
  ].join('');
  document.head.appendChild(s);
})();

// ========== ステップ定義 ==========
var TUTORIAL_STEPS = [
  {
    title: 'はじめまして！',
    desc: 'ぼくはスプリグ！\nこの庭園で君の成長をサポートするよ。\nこれからアプリの使い方を案内するね。',
    sprig: 'normal',
    highlight: null,
    onEnter: null,
    onLeave: null
  },
  {
    title: 'Sproutへようこそ！',
    desc: 'Sproutは学習・作業を記録して、知識を育てるアプリです。\nまず基本的な使い方を見てみましょう！',
    sprig: 'normal',
    highlight: null,
    onEnter: null,
    onLeave: null
  },
  {
    title: 'タスクを記録する',
    desc: '「記録」ボタンを押すと、タスク進捗や知識メモを記録できます。\n記録するたびに経験値とめぶきのみずが溜まります。',
    sprig: 'happy',
    highlight: '#gardenRecordMenuBtn',
    highlightExtra: null,
    onEnter: function () {
      tutCloseAllDropdowns();
      setTimeout(function () {
        if (_currentStep !== 2) return;
        var drop = document.getElementById('gardenRecordDropdown');
        if (!drop) return;
        tutClearSpotlight();
        var navBar = document.getElementById('gardenBottomBtns');
        var navBarRect = navBar ? navBar.getBoundingClientRect() : null;
        if (navBarRect) {
          drop.style.bottom = (window.innerHeight - navBarRect.top + 5) + 'px';
        }
        drop.style.display = 'block';
        drop.classList.add('tutorial-spotlight-floating');
        _spotlightEl = drop;
      }, 1600);
    },
    onLeave: function () {
      var drop = document.getElementById('gardenRecordDropdown');
      if (drop) drop.style.bottom = '';
      tutCloseAllDropdowns();
    }
  },
  {
    title: 'タスク一覧を確認する',
    desc: '左上のパネルに今日のタスクが表示されます。\nタスクの進捗を更新して記録を積み上げましょう。',
    sprig: 'normal',
    highlight: '#gardenTaskPanel',
    onEnter: function () {
      tutCloseAllDropdowns();
    },
    onLeave: null
  },
  {
    title: 'ショップで強化する',
    desc: '「ショップ」ボタンからアイテムを購入できます。\nめぶきのみずを使って、タスクをもっとパワーアップ！',
    sprig: 'thinking',
    highlight: '#gardenShopBtn',
    onEnter: null,
    onLeave: null
  },
  {
    title: 'めぶきのみず',
    desc: '記録するたびにめぶきのみずが溜まります。\nショップのアイテム購入に使いましょう。\nチュートリアル完了で +300 プレゼントします。',
    sprig: 'surprised',
    highlight: '#gardenHud',
    onEnter: function () {
      tutAnimateMebuki();
    },
    onLeave: null
  },
  {
    title: 'チュートリアル完了！',
    desc: 'お疲れさまでした。\nここからは自分のペースで記録を積み上げていきましょう。\nめぶきのみずを 300 受け取ってください。',
    sprig: 'happy',
    highlight: null,
    onEnter: function () {
      tutCloseAllDropdowns();
    },
    onLeave: null
  }
];

var _currentStep = 0;
var _spotlightEl = null;
var _spotlightExtras = [];

// ========== スポットライト ==========
function tutSetSpotlight(selector, extraSelectors) {
  tutClearSpotlight();
  if (!selector) return;
  var el = document.querySelector(selector);
  if (!el) return;
  _spotlightEl = el;
  el.classList.add('tutorial-spotlight');
  el.scrollIntoView({ behavior: 'smooth', block: 'nearest' });

  if (extraSelectors) {
    var extras = Array.isArray(extraSelectors) ? extraSelectors : [extraSelectors];
    extras.forEach(function (sel) {
      var extra = document.querySelector(sel);
      if (extra) {
        extra.classList.add('tutorial-spotlight-inner');
        _spotlightExtras.push(extra);
      }
    });
  }
}

function tutClearSpotlight() {
  if (_spotlightEl) {
    _spotlightEl.classList.remove('tutorial-spotlight');
    _spotlightEl.classList.remove('tutorial-spotlight-floating');
    _spotlightEl = null;
  }
  _spotlightExtras.forEach(function (el) {
    el.classList.remove('tutorial-spotlight-inner');
  });
  _spotlightExtras = [];
}

// ========== ドロップダウン制御 ==========
function tutCloseAllDropdowns() {
  ['gardenNavDropdown', 'gardenRecordDropdown', 'gardenSettingsDropdown'].forEach(function (id) {
    var el = document.getElementById(id);
    if (el) el.style.display = 'none';
  });
}

// ========== めぶきのみずアニメーション ==========
function tutAnimateMebuki() {
  var mebukiEl = document.getElementById('gardenHudMebuki');
  if (!mebukiEl) return;
  var rect = mebukiEl.getBoundingClientRect();
  var badge = document.createElement('div');
  badge.textContent = '+300';
  badge.style.cssText = [
    'position:fixed',
    'left:' + (rect.left + rect.width / 2) + 'px',
    'top:' + rect.top + 'px',
    'transform:translateX(-50%)',
    'font-size:20px',
    'font-weight:800',
    'color:#0369a1',
    'z-index:9200',
    'pointer-events:none',
    'animation:tutorialFloatUp 1.5s ease-out forwards'
  ].join(';');
  document.body.appendChild(badge);
  setTimeout(function () { badge.remove(); }, 1600);
}

// ========== ダイアログ位置調整 ==========
function tutPositionDialog(highlightSelector) {
  var dialog = document.getElementById('tutorialDialog');
  if (!dialog) return;

  var navBar = document.getElementById('gardenBottomBtns');
  var navBarRect = navBar ? navBar.getBoundingClientRect() : null;
  var safeBottom = navBarRect
    ? (window.innerHeight - navBarRect.top + 150)
    : 290;

  dialog.style.top = '';
  dialog.style.bottom = safeBottom + 'px';
}

// ========== ステップ描画 ==========
function tutRenderStep(step) {
  _currentStep = step;
  var data = TUTORIAL_STEPS[step];

  var titleEl = document.getElementById('tutorialTitle');
  var descEl  = document.getElementById('tutorialDesc');
  var counter = document.getElementById('tutorialCounter');
  var imgEl   = document.getElementById('tutorialSprigImg');
  var prevBtn = document.getElementById('tutorialPrev');
  var nextBtn = document.getElementById('tutorialNext');
  var skipBtn = document.getElementById('tutorialSkip');

  if (!titleEl) return;

  titleEl.textContent = data.title;
  descEl.style.whiteSpace = 'pre-line';
  descEl.textContent = data.desc;
  counter.textContent = (step + 1) + ' / ' + TUTORIAL_STEPS.length;

  if (imgEl) {
    imgEl.src = '/img/sprig/sprig-' + (data.sprig || 'normal') + '.png';
  }

  prevBtn.style.visibility = step === 0 ? 'hidden' : 'visible';

  var isLast = step === TUTORIAL_STEPS.length - 1;
  if (isLast) {
    nextBtn.innerHTML = '受け取る<i data-lucide="leaf" style="width:14px;height:14px;vertical-align:middle;margin-left:3px;"></i>';
  } else {
    nextBtn.innerHTML = '次へ<i data-lucide="chevron-right" style="width:14px;height:14px;vertical-align:middle;margin-left:2px;"></i>';
  }
  if (typeof lucide !== 'undefined') lucide.createIcons();
  skipBtn.style.display = isLast ? 'none' : '';

  tutSetSpotlight(data.highlight, data.highlightExtra || null);
  tutPositionDialog(data.highlight);

  if (data.onEnter) setTimeout(data.onEnter, 50);
}

// ========== 表示 / 非表示 ==========
function tutShow() {
  var overlay = document.getElementById('tutorialOverlay');
  if (overlay) overlay.style.display = '';
  tutRenderStep(0);
}

function tutHide() {
  var overlay = document.getElementById('tutorialOverlay');
  if (overlay) overlay.style.display = 'none';
  tutClearSpotlight();
  tutCloseAllDropdowns();
}

// ========== 完了API ==========
function tutComplete(withReward) {
  fetch('/tutorial/complete', { method: 'POST' })
    .then(function (res) { return res.json(); })
    .then(function (data) {
      tutHide();
      if (withReward && data.success) {
        var mebukiEl = document.getElementById('gardenHudMebuki');
        if (mebukiEl) {
          mebukiEl.textContent = (parseInt(mebukiEl.textContent, 10) || 0) + data.rewardMebuki;
        }
        tutShowToast('チュートリアル完了！めぶきのみずを' + data.rewardMebuki + 'つ獲得しました🌱');
      }
    })
    .catch(function () { tutHide(); });
}

// ========== トースト ==========
function tutShowToast(message) {
  var toast = document.getElementById('tutorialToast');
  if (!toast) {
    toast = document.createElement('div');
    toast.id = 'tutorialToast';
    toast.style.cssText = [
      'position:fixed', 'bottom:80px', 'left:50%', 'transform:translateX(-50%)',
      'background:#2d6a4f', 'color:#fff', 'padding:12px 20px',
      'border-radius:8px', 'font-size:14px', 'z-index:9999',
      'box-shadow:0 2px 8px rgba(0,0,0,0.2)', 'text-align:center', 'white-space:nowrap'
    ].join(';');
    document.body.appendChild(toast);
  }
  toast.textContent = message;
  toast.style.display = 'block';
  setTimeout(function () { toast.style.display = 'none'; }, 3500);
}

// ========== イベント登録 ==========
document.addEventListener('DOMContentLoaded', function () {
  var prevBtn = document.getElementById('tutorialPrev');
  var nextBtn = document.getElementById('tutorialNext');
  var skipBtn = document.getElementById('tutorialSkip');
  var overlay = document.getElementById('tutorialOverlay');

  if (!prevBtn || !overlay) return;

  // 初回描画
  tutRenderStep(0);

  prevBtn.addEventListener('click', function () {
    var step = _currentStep;
    var leaving = TUTORIAL_STEPS[step];
    if (leaving.onLeave) leaving.onLeave();
    if (step > 0) tutRenderStep(step - 1);
  });

  nextBtn.addEventListener('click', function () {
    var step = _currentStep;
    var leaving = TUTORIAL_STEPS[step];
    if (leaving.onLeave) leaving.onLeave();
    if (step < TUTORIAL_STEPS.length - 1) {
      tutRenderStep(step + 1);
    } else {
      tutComplete(true);
    }
  });

  skipBtn.addEventListener('click', function () {
    tutComplete(false);
  });
});
