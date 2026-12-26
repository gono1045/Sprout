/**
 * tasks.js
 * タスク一覧画面制御
 */

var SCREEN_ID = 'tasks';
var _this = {};

$(function () {
  var showCompleted = false;

  sprout.util.applyScreenIdPrefix($('#tasksRoot'), SCREEN_ID);

  _this.tableId             = sprout.util.getId(SCREEN_ID, 'sproutTable');
  _this.toggleCompletedBtnId = sprout.util.getId(SCREEN_ID, 'toggleCompletedBtn');
  _this.taskSearchInputId   = sprout.util.getId(SCREEN_ID, 'taskSearchInput');
  _this.userMenuButtonId    = sprout.util.getId(SCREEN_ID, 'userMenuButton');
  _this.userMenuDropdownId  = sprout.util.getId(SCREEN_ID, 'userMenuDropdown');
  _this.themeToggleId       = sprout.util.getId(SCREEN_ID, 'themeToggle');
  _this.createTaskModalButtonId = sprout.util.getId(SCREEN_ID, 'createTaskModalButton');

  var _allItems    = [];
  var _allTagData  = null;
  var _searchQuery = '';

  // ===== ストリークタブ切り替え =====
  var STREAK_TABS = ['Week', 'Month', 'Year'];
  var _activeStreakTab = 'Week';

  function sid(id) { return sprout.util.getId(SCREEN_ID, id); }

  function switchStreakTab(tab) {
    _activeStreakTab = tab;
    STREAK_TABS.forEach(function(t) {
      var $btn   = $(sid('tasksStreakTab' + t));
      var $panel = $(sid('tasksStreakPanel' + t));
      if (t === tab) {
        $btn.removeClass('tasks-streak-tab-inactive').addClass('tasks-streak-tab-active');
        $panel.css('display', 'flex').removeClass('hidden');
      } else {
        $btn.removeClass('tasks-streak-tab-active').addClass('tasks-streak-tab-inactive');
        $panel.css('display', 'none').addClass('hidden');
      }
    });
  }

  STREAK_TABS.forEach(function(t) {
    $(sid('tasksStreakTab' + t)).on('click', function() { switchStreakTab(t); });
  });

  // ===== データロード =====
  function loadItems() {
    $.when(
      $.getJSON('/task/list'),
      $.ajax({ url: '/items/tags/all', type: 'GET', dataType: 'json', cache: false })
    ).done(function(itemsRes, tagsRes) {
      _allItems = (itemsRes && itemsRes[0]) || [];
      var itemTagMap = (tagsRes && tagsRes[0]) || {};
      _allItems.forEach(function(item) {
        item._tagIds = itemTagMap[item.id] || [];
      });
      renderTable(getFilteredItems());
      openTimerFromQuery();
    }).fail(function() {
      sprout.message.toast({ message: 'タスクの読み込みに失敗しました', type: 'error' });
    });
  }

  // タグ詳細の「記録」から来た場合は、対象タスクのタイマー画面を開く
  function openTimerFromQuery() {
    var itemId = new URLSearchParams(location.search).get('itemId');
    if (!/^\d+$/.test(itemId || '')) return;
    history.replaceState(null, '', location.pathname);
    $(_this.tableId).find('.btn-measure[data-item-id="' + itemId + '"]').trigger('click');
  }

  function loadTags() {
    return $.ajax({ url: '/tags/all', type: 'GET', dataType: 'json', cache: false })
      .done(function(tagData) { _allTagData = tagData; });
  }

  function getFilteredItems() {
    var items = _allItems;
    if (!showCompleted) {
      items = items.filter(function(item) { return item.statusCd !== 3; });
    }
    if (_searchQuery) {
      var q = _searchQuery.toLowerCase();
      items = items.filter(function(item) {
        return item.title && item.title.toLowerCase().indexOf(q) !== -1;
      });
    }
    return items;
  }

  // ===== テーブルレンダリング =====
  function renderTable(items) {
    var $body = $(sprout.util.getId(SCREEN_ID, 'sproutTableBody'));
    $body.empty();

    if (!items || items.length === 0) {
      $body.append('<div class="text-center py-8 text-gray-400 text-sm">タスクがありません</div>');
      _appendAddRow($body);
      return;
    }

    $.each(items, function(i, item) {
      var deadline = item.deadline ? dayjs(item.deadline).format('MM/DD') : '-';
      var $row = $('<div></div>')
        .addClass('tbl-row tbl-data-row border-b border-gray-100 dark:border-gray-700')
        .attr('data-item-id', item.id);

      var detailText = item.detail || '';
      var detailDisplay = detailText.length > 40
        ? escapeHtml(detailText.substring(0, 40)) + '…'
        : (escapeHtml(detailText) || '-');

      $row.html(
        '<div class="tbl-cell"></div>' +
        '<div class="tbl-cell" data-inline-field="title" style="position:relative;">' +
          '<span class="sprout-link" style="display:block;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;">' + escapeHtml(item.title) + '</span>' +
        '</div>' +
        '<div class="tbl-cell">' +
          '<div class="sprout-tag-mount" data-item-id="' + item.id + '"></div>' +
        '</div>' +
        '<div class="tbl-cell" data-inline-field="statusCd">' +
          renderStatusPill(item.statusCd, item.statusName) +
        '</div>' +
        '<div class="tbl-cell" data-inline-field="priorityCd">' +
          renderPriorityPill(item.priorityCd, item.priorityName) +
        '</div>' +
        '<div class="tbl-cell sprout-link" data-inline-field="deadline">' + deadline + '</div>' +
        '<div class="tbl-cell sprout-link" data-inline-field="detail" title="' + escapeHtml(detailText) + '">' + detailDisplay + '</div>' +
        '<div class="tbl-cell text-xs text-gray-500">-</div>' +
        '<div class="tbl-cell flex items-center gap-1" style="padding-left:4px;padding-right:12px;">' +
          (item._tagIds && item._tagIds.length > 0
            ? '<button class="btn-measure flex items-center justify-center w-7 h-7 rounded hover:bg-green-100 dark:hover:bg-green-900/30 text-gray-400 hover:text-green-600 transition" data-item-id="' + item.id + '" data-item-title="' + escapeHtml(item.title) + '" aria-label="工数計測" title="工数を計測する">' +
                '<i data-lucide="timer" style="width:15px;height:15px;"></i>' +
              '</button>'
            : '<button class="btn-measure flex items-center justify-center w-7 h-7 rounded text-gray-300 dark:text-gray-600 cursor-not-allowed" disabled aria-label="工数計測（タグなし）" title="タグを設定すると計測できます">' +
                '<i data-lucide="timer" style="width:15px;height:15px;"></i>' +
              '</button>'
          ) +
          '<button class="btn-record flex items-center justify-center w-7 h-7 rounded hover:bg-blue-50 dark:hover:bg-blue-900/30 text-gray-400 hover:text-blue-500 transition cursor-pointer" data-item-id="' + item.id + '" data-item-title="' + escapeHtml(item.title) + '" aria-label="記録" title="記録する">' +
            '<i data-lucide="pencil" style="width:14px;height:14px;"></i>' +
          '</button>' +
        '</div>'
      );

      $body.append($row);
    });

    $body.find('.sprout-tag-mount').each(function() {
      var $el = $(this);
      if ($el.data('mounted')) return;
      var itemId = $el.data('item-id');
      var item = _allItems.find(function(i) { return i.id === itemId; });

      var initialTags = null;
      if (item && item._tagIds && _allTagData && _allTagData.tagList) {
        initialTags = item._tagIds
          .map(function(tagId) {
            return _allTagData.tagList.find(function(t) { return String(t.tagId) === String(tagId); });
          })
          .filter(Boolean);
      }

      sprout.tags.mount({ el: this, itemId: itemId, initialTags: initialTags });
      $el.data('mounted', true);
    });

    if (typeof lucide !== 'undefined') {
      lucide.createIcons({ nodes: $body[0] ? [$body[0]] : [] });
    }

    _appendAddRow($body);
  }

  function _appendAddRow($body) {
    var $addRow = $('<div></div>')
      .addClass('tbl-row border-b border-gray-100 dark:border-gray-700 tbl-add-row')
      .css('cursor', 'pointer');

    $addRow.html(
      '<div class="tbl-cell"></div>' +
      '<div class="tbl-cell" style="grid-column: 2 / span 8;">' +
        '<span class="tbl-add-placeholder text-xs text-gray-400 dark:text-gray-500 flex items-center gap-1.5 select-none">' +
          '<i data-lucide="plus" style="width:13px;height:13px;"></i> タスクを追加' +
        '</span>' +
        '<input type="text" class="tbl-add-input inline-edit-input hidden" ' +
               'placeholder="タスク名を入力して Enter" style="width:100%;max-width:400px;" />' +
      '</div>'
    );

    $body.append($addRow);
    if (typeof lucide !== 'undefined') {
      lucide.createIcons({ nodes: [$addRow[0]] });
    }

    $addRow.off('click.addRow').on('click.addRow', function(e) {
      if ($(e.target).is('input')) return;
      $addRow.find('.tbl-add-placeholder').addClass('hidden');
      var $inp = $addRow.find('.tbl-add-input').removeClass('hidden').focus();

      var submitted = false;
      $inp.off('keydown.addRow').on('keydown.addRow', function(ev) {
        if (ev.key === 'Enter') {
          if (submitted) return;
          var title = $inp.val().trim();
          $inp.val('');
          submitted = true;
          if (!title) {
            $addRow.find('.tbl-add-placeholder').removeClass('hidden');
            $inp.addClass('hidden');
            submitted = false;
            return;
          }
          _quickCreateTask(title);
        }
        if (ev.key === 'Escape') {
          submitted = true;
          $inp.val('');
          $addRow.find('.tbl-add-placeholder').removeClass('hidden');
          $inp.addClass('hidden');
        }
      });

      $inp.off('blur.addRow').on('blur.addRow', function() {
        setTimeout(function() {
          if (submitted) return;
          var title = $inp.val().trim();
          $inp.val('');
          submitted = true;
          if (!title) {
            $addRow.find('.tbl-add-placeholder').removeClass('hidden');
            $inp.addClass('hidden');
            return;
          }
          _quickCreateTask(title);
        }, 100);
      });
    });
  }

  function _quickCreateTask(title) {
    $.ajax({
      url: '/task/create',
      type: 'POST',
      data: { title: title }
    }).done(function() {
      sprout.message.toast({ message: 'タスクを作成しました', type: 'success' });
      loadItems();
    }).fail(function() {
      sprout.message.toast({ message: 'タスクの作成に失敗しました', type: 'error' });
    });
  }

  // ===== ステータス / 優先度ピル =====
  function renderStatusPill(statusCd, statusName) {
    var cls = 'status-pill';
    if (statusCd === 1)      cls += ' status-pill--todo';
    else if (statusCd === 2) cls += ' status-pill--doing';
    else if (statusCd === 3) cls += ' status-pill--done';
    return '<span class="' + cls + '">' + escapeHtml(statusName || '-') + '</span>';
  }

  function renderPriorityPill(priorityCd, priorityName) {
    var cls = 'priority-pill';
    if (priorityCd === 3)      cls += ' priority-pill--high';
    else if (priorityCd === 2) cls += ' priority-pill--mid';
    else                       cls += ' priority-pill--low';
    return '<span class="' + cls + '">' + escapeHtml(priorityName || '-') + '</span>';
  }

  function escapeHtml(str) {
    if (!str) return '';
    return String(str)
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;');
  }

  // ===== テーマ切替 =====
  var $html = $('html');

  function _applyTheme(theme) {
    $html.toggleClass('dark', theme === 'dark');
    $html.attr('data-theme', theme);
    var iconName = theme === 'dark' ? 'sun' : 'moon';
    $(_this.themeToggleId).html('<i data-lucide="' + iconName + '"></i>');
    if (typeof lucide !== 'undefined') lucide.createIcons();
  }

  var savedTheme = localStorage.getItem('sprout-theme') || 'light';
  _applyTheme(savedTheme);

  $(_this.themeToggleId).off('click.toggleTheme').on('click.toggleTheme', function() {
    var newTheme = $html.hasClass('dark') ? 'light' : 'dark';
    _applyTheme(newTheme);
    localStorage.setItem('sprout-theme', newTheme);
  });

  // ===== ユーザーメニュー =====
  $(_this.userMenuButtonId).off('click.userMenu').on('click.userMenu', function(e) {
    e.stopPropagation();
    $(_this.userMenuDropdownId).toggleClass('hidden');
  });

  $(document).off('click.userMenu').on('click.userMenu', function() {
    $(_this.userMenuDropdownId).addClass('hidden');
  });

  // ===== 完了済みトグル =====
  $(_this.toggleCompletedBtnId).off('click.toggleCompleted').on('click.toggleCompleted', function() {
    showCompleted = !showCompleted;
    $(this).text(showCompleted ? '完了済みを非表示' : '完了済みを表示');
    renderTable(getFilteredItems());
  });

  // ===== 検索 =====
  var _searchTimer = null;
  $(_this.taskSearchInputId).off('input.search').on('input.search', function() {
    clearTimeout(_searchTimer);
    var q = $(this).val();
    _searchTimer = setTimeout(function() {
      _searchQuery = q;
      renderTable(getFilteredItems());
    }, 200);
  });

  // ===== 新規タスクボタン =====
  $(_this.createTaskModalButtonId).off('click.createTask').on('click.createTask', function() {
    sprout.util.openModal({
      modalId: 'itemUpdateModal',
      url: '/modal/update',
      data: { modalFlg: 0 },
      callBack: function($modalEl) { itemUpdateModal.init($modalEl); }
    });
  });

  // ===== 詳細モーダル（鉛筆ボタン） =====
  $(_this.tableId)
    .off('click.openUpdateModal')
    .on('click.openUpdateModal', '.btn-record', function(e) {
      e.stopPropagation();
      var itemId = $(this).data('item-id');
      if (!itemId) return;
      sprout.util.openModal({
        modalId: 'itemUpdateModal',
        url: '/modal/update',
        data: { modalFlg: 1, id: itemId },
        callBack: function($modalEl) { itemUpdateModal.init($modalEl); }
      });
    });

  // ===== タイマーモーダル =====
  $(_this.tableId)
    .off('click.openTimerModal')
    .on('click.openTimerModal', '.btn-measure:not([disabled])', function(e) {
      e.stopPropagation();
      var itemId    = $(this).data('item-id');
      var itemTitle = $(this).data('item-title');
      if (!itemId) return;
      sprout.util.openModal({
        modalId: 'timerModal',
        url: '/work-log/modal',
        data: { itemId: itemId, itemTitle: itemTitle },
        skipFormCheck: true,
        callBack: function($modalEl) {
          $modalEl.off('click.modal-bg').on('click.modal-bg', function(ev) {
            if (ev.target !== this) return;
            var state = localStorage.getItem('sprout_timer_state') || 'idle';
            if (state === 'idle') { $modalEl.remove(); }
          });
          $(document).off('keydown.modal').on('keydown.modal', function(ev) {
            if (ev.key !== 'Escape') return;
            var state = localStorage.getItem('sprout_timer_state') || 'idle';
            if (state === 'idle') {
              $(document).off('keydown.modal');
              $modalEl.remove();
            }
          });
          timerModal.init($modalEl);
        }
      });
    });

  // ===== インライン編集 =====

  var INLINE_STATUS_OPTS = [
    { cd: 1, name: '未着手', cls: 'status-pill status-pill--todo' },
    { cd: 2, name: '進行中', cls: 'status-pill status-pill--doing' },
    { cd: 3, name: '完了',   cls: 'status-pill status-pill--done' }
  ];
  var INLINE_PRIORITY_OPTS = [
    { cd: 3, name: '高', cls: 'priority-pill priority-pill--high' },
    { cd: 2, name: '中', cls: 'priority-pill priority-pill--mid' },
    { cd: 1, name: '低', cls: 'priority-pill priority-pill--low' }
  ];

  var _activeInlineClose = null;

  function _closeActiveInline() {
    if (_activeInlineClose) { _activeInlineClose(); _activeInlineClose = null; }
  }

  function inlineSave(item, changes) {
    var updated = $.extend({}, item, changes);
    var deadlineStr = '';
    if (updated.deadline) {
      deadlineStr = dayjs(updated.deadline).format('YYYY/MM/DD');
    }
    return $.ajax({
      url: '/task/update',
      type: 'POST',
      data: {
        id: updated.id,
        title: updated.title || '',
        statusCd: updated.statusCd,
        priorityCd: updated.priorityCd,
        deadline: deadlineStr,
        detail: updated.detail || ''
      }
    }).done(function() {
      var idx = _allItems.findIndex(function(i) { return i.id === item.id; });
      if (idx !== -1) $.extend(_allItems[idx], changes);
      sprout.message.toast({ message: '保存しました', type: 'success' });
    }).fail(function() {
      sprout.message.toast({ message: '保存に失敗しました', type: 'error' });
    });
  }

  function startTextEdit($cell, currentVal, onSave, onCancel) {
    var $input = $('<input type="text" class="inline-edit-input">').val(currentVal || '');
    $cell.html($input);
    $input.focus().select();
    var committed = false;

    function doSave(fromKeyboard) {
      if (committed) return;
      var result = onSave($input.val(), $input, fromKeyboard);
      if (result === false) return;
      committed = true;
      _activeInlineClose = null;
      $input.off('blur.inlineEdit');
    }
    function doCancel() {
      if (committed) return;
      committed = true;
      _activeInlineClose = null;
      $input.off('blur.inlineEdit');
      onCancel();
    }

    _activeInlineClose = function() { doSave(false); };

    $input
      .on('blur.inlineEdit', function() { doSave(false); })
      .on('keydown.inlineEdit', function(e) {
        if (e.key === 'Escape') { doCancel(); }
        else if (e.key === 'Enter' && !e.isComposing) { e.preventDefault(); doSave(true); }
      });
  }

  function startDropdownEdit($cell, options, onSave) {
    var rect = $cell[0].getBoundingClientRect();
    var optHtml = options.map(function(opt) {
      return '<div class="sprout-inline-opt" data-cd="' + opt.cd + '" ' +
        'style="padding:5px 10px;cursor:pointer;border-radius:7px;">' +
        '<span class="' + opt.cls + '">' + opt.name + '</span></div>';
    }).join('');

    var maxHeight = 220;
    var top = rect.bottom + 2;
    if (top + maxHeight > window.innerHeight) {
      top = Math.max(8, rect.top - maxHeight - 2);
    }

    var $dd = $('<div id="sprout-inline-dropdown" style="' +
      'position:fixed;left:' + rect.left + 'px;top:' + top + 'px;' +
      'max-height:' + maxHeight + 'px;overflow-y:auto;z-index:99999;' +
      'background:var(--card,#fff);border:1px solid var(--line,#E6DFCD);' +
      'border-radius:10px;box-shadow:0 4px 20px rgba(27,67,50,0.12);' +
      'padding:6px;display:flex;flex-direction:column;gap:3px;' +
    '">' + optHtml + '</div>');
    $('body').append($dd);

    function closeDropdown() {
      if (_activeInlineClose === closeDropdown) _activeInlineClose = null;
      $dd.remove();
      $(document).off('click.inlineDropdown keydown.inlineDropdownEsc');
      document.removeEventListener('scroll', onScroll, true);
    }
    function onScroll(e) {
      if ($dd[0].contains(e.target)) return;
      closeDropdown();
    }
    _activeInlineClose = closeDropdown;

    $(document)
      .off('click.inlineDropdown')
      .on('click.inlineDropdown', function(e) {
        var $opt = $(e.target).closest('.sprout-inline-opt');
        if ($opt.length) {
          var cd = Number($opt.data('cd'));
          closeDropdown();
          onSave(cd);
          return;
        }
        if (!$(e.target).closest('#sprout-inline-dropdown').length) {
          closeDropdown();
        }
      });

    $(document)
      .off('keydown.inlineDropdownEsc')
      .on('keydown.inlineDropdownEsc', function(e) {
        if (e.key === 'Escape') { closeDropdown(); }
      });

    document.addEventListener('scroll', onScroll, true);
  }

  function startDateEdit($cell, currentDeadline, onSave, onCancel) {
    var defaultDate = currentDeadline ? dayjs(currentDeadline).toDate() : null;
    var $input = $('<input type="text" class="inline-edit-input" readonly placeholder="日付を選択">');
    $cell.html($input);
    var committed = false;

    var fp = flatpickr($input[0], {
      locale: 'ja',
      dateFormat: 'Y/m/d',
      defaultDate: defaultDate,
      disableMobile: true,
      allowInput: false,
      onClose: function(selectedDates) {
        if (committed) return;
        committed = true;
        _activeInlineClose = null;
        fp.destroy();
        if (selectedDates.length > 0) {
          onSave(dayjs(selectedDates[0]).format('YYYY-MM-DD'));
        } else {
          onCancel();
        }
      }
    });

    _activeInlineClose = function() {
      if (committed) return;
      fp.close();
    };

    $input.on('keydown.inlineEdit', function(e) {
      if (e.key === 'Escape') {
        if (committed) return;
        committed = true;
        _activeInlineClose = null;
        fp.close();
        fp.destroy();
        onCancel();
      }
    });

    fp.open();
  }

  $(_this.tableId)
    .off('click.inlineEdit')
    .on('click.inlineEdit', '.tbl-cell[data-inline-field]', function(e) {
      e.stopPropagation();

      if ($(e.target).closest('.btn-record, .btn-measure').length) return;
      if ($(this).find('input, textarea').length) return;

      _closeActiveInline();
      if (typeof sprout !== 'undefined' && sprout.tags && typeof sprout.tags.closeActiveEdit === 'function') {
        sprout.tags.closeActiveEdit();
      }

      var field = $(this).data('inline-field');
      var $cell = $(this);
      var itemId = Number($cell.closest('.tbl-data-row').data('item-id'));
      var item = _allItems.find(function(i) { return i.id === itemId; });
      if (!item) return;

      var origHtml = $cell.html();

      switch (field) {
        case 'title':
          startTextEdit($cell, item.title,
            function(newVal, $inp, fromKeyboard) {
              if (!newVal.trim()) {
                if (fromKeyboard) {
                  $inp.css({ 'border': '1.5px solid #ef4444', 'border-radius': '3px', 'padding': '2px 4px', 'background': 'rgba(239,68,68,0.1)' });
                  sprout.message.toast({ message: 'タイトルを入力してください', type: 'error' });
                  setTimeout(function() { $inp.select(); }, 10);
                } else {
                  $cell.html(origHtml);
                }
                return false;
              }
              inlineSave(item, { title: newVal.trim() })
                .done(function() {
                  var u = _allItems.find(function(i) { return i.id === itemId; });
                  $cell.html('<span class="sprout-link" style="display:block;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;">' + escapeHtml(u.title) + '</span>');
                })
                .fail(function() { $cell.html(origHtml); });
            },
            function() { $cell.html(origHtml); }
          );
          break;

        case 'detail':
          startTextEdit($cell, item.detail || '',
            function(newVal) {
              inlineSave(item, { detail: newVal })
                .done(function() {
                  var u = _allItems.find(function(i) { return i.id === itemId; });
                  var dt = u.detail || '';
                  var disp = dt.length > 40 ? escapeHtml(dt.substring(0, 40)) + '…' : (escapeHtml(dt) || '-');
                  $cell.html('<span title="' + escapeHtml(dt) + '">' + disp + '</span>');
                  $cell.attr('title', escapeHtml(dt));
                })
                .fail(function() { $cell.html(origHtml); });
            },
            function() { $cell.html(origHtml); }
          );
          break;

        case 'statusCd':
          startDropdownEdit($cell, INLINE_STATUS_OPTS, function(newCd) {
            var opt = INLINE_STATUS_OPTS.find(function(o) { return o.cd === newCd; });
            inlineSave(item, { statusCd: newCd, statusName: opt ? opt.name : '' })
              .done(function() { renderTable(getFilteredItems()); })
              .fail(function() { $cell.html(origHtml); });
          });
          break;

        case 'priorityCd':
          startDropdownEdit($cell, INLINE_PRIORITY_OPTS, function(newCd) {
            var opt = INLINE_PRIORITY_OPTS.find(function(o) { return o.cd === newCd; });
            inlineSave(item, { priorityCd: newCd, priorityName: opt ? opt.name : '' })
              .done(function() {
                var u = _allItems.find(function(i) { return i.id === itemId; });
                $cell.html(renderPriorityPill(u.priorityCd, u.priorityName));
              })
              .fail(function() { $cell.html(origHtml); });
          });
          break;

        case 'deadline':
          startDateEdit($cell, item.deadline,
            function(newIsoDate) {
              inlineSave(item, { deadline: newIsoDate })
                .done(function() {
                  var u = _allItems.find(function(i) { return i.id === itemId; });
                  $cell.html(u.deadline ? dayjs(u.deadline).format('MM/DD') : '-');
                })
                .fail(function() { $cell.html(origHtml); });
            },
            function() { $cell.html(origHtml); }
          );
          break;
      }
    });

  // ===== タスク更新イベント =====
  $(document).on('sprout:task-updated', function() { loadItems(); });
  $(document).on('sprout:tag-deleted',  function() { loadTags().always(loadItems); });
  $(document).on('sprout:tags-updated', function() { loadTags(); });

  // ===== 初期ロード =====
  loadTags().always(loadItems);
});
