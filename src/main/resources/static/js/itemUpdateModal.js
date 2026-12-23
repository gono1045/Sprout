/**
 * itemUpdateModal.js
 * タスク作成・更新モーダル制御
 */

var itemUpdateModal = (function () {

  const SCREEN_ID = 'itemUpdateModal';
  let _this = {};
  let _validationToastEl = null;

  function showValidationToast(message) {
    if (_validationToastEl) _validationToastEl.remove();
    const toast = document.createElement('div');
    toast.className = 'fixed top-5 right-5 z-50 px-4 py-3 rounded shadow text-white bg-red-600';
    toast.textContent = message;
    document.body.append(toast);
    _validationToastEl = toast;
  }

  function clearValidationToast() {
    if (_validationToastEl) {
      _validationToastEl.remove();
      _validationToastEl = null;
    }
  }

  /**
   * 初期化
   * @param {jQuery} $modalEl - openModal から渡されるモーダル要素
   */
  function init($modalEl, options) {
    options = options || {};

    if (!$modalEl || !$modalEl.length) {
      console.error('itemUpdateModal.init: $modalEl が不正です');
      return;
    }

    _this.modalEl = $modalEl;
    _this.formId = sprout.util.getId(SCREEN_ID, 'sproutItemListForm');
    _this.deadlineId = sprout.util.getId(SCREEN_ID, 'deadline');
    _this.deadlineIconId = sprout.util.getId(SCREEN_ID, 'deadlineIcon');
    _this.submitBtnId = sprout.util.getId(SCREEN_ID, 'submitBtn');
    _this.modalFlgId = sprout.util.getId(SCREEN_ID, 'modalFlg');
    _this.deleteBtnId = sprout.util.getId(SCREEN_ID, 'deleteBtn');
    _this.itemId = sprout.util.getId(SCREEN_ID, 'id');
    _this.tagId = sprout.util.getId(SCREEN_ID, 'tagId');

    initDatePicker();

    // 追加・更新ボタンクリック
    $(_this.submitBtnId).off('click.modal').on('click.modal', function(e) {
      e.preventDefault();

      // flatpickrカレンダーを閉じる
      const fpInstance = $(_this.deadlineId)[0]?._flatpickr;
      if (fpInstance) fpInstance.close();

      var modalFlg = $(_this.modalFlgId).val();

      // 登録
      if (modalFlg == 0) {
        const $titleInput = _this.modalEl.find('[name="title"]');
        const title = $titleInput.val();
        if (!title || !title.trim()) {
          $titleInput[0].style.borderColor = 'rgb(239, 68, 68)';
          $titleInput[0].style.backgroundColor = 'rgb(254, 242, 242)';
          $titleInput.one('input.validation', function() {
            this.style.borderColor = '';
            this.style.backgroundColor = '';
            clearValidationToast();
          });
          showValidationToast('タイトルを入力してください');
          return;
        }
        $titleInput[0].style.borderColor = '';
        $titleInput[0].style.backgroundColor = '';
        clearValidationToast();
        sprout.util.sendForm({
          url: "/task/new",
          form: _this.formId,
          callBack: function(res) {
            const itemId = res.id;
            const tagIds = _this.modalEl.find('.sprout-tag-mount').data('sproutTagsState')?.tags.map(t => t.tagId) ?? [];

            if (tagIds.length) {
              $.post(`/items/${itemId}/tags`, { tagIds: tagIds })
                .done(closeModalCallBack)
                .fail(() => alert('タグ登録に失敗しました'));
            } else {
              closeModalCallBack();
            }
          }
        });
      }

      // 更新
      if (modalFlg == 1) {
        const $titleInput = _this.modalEl.find('[name="title"]');
        const title = $titleInput.val();
        if (!title || !title.trim()) {
          $titleInput[0].style.borderColor = 'rgb(239, 68, 68)';
          $titleInput[0].style.backgroundColor = 'rgb(254, 242, 242)';
          $titleInput.one('input.validation', function() {
            this.style.borderColor = '';
            this.style.backgroundColor = '';
            clearValidationToast();
          });
          showValidationToast('タイトルを入力してください');
          return;
        }
        $titleInput[0].style.borderColor = '';
        $titleInput[0].style.backgroundColor = '';
        clearValidationToast();
        sprout.util.sendForm({
            url: "/task/update",
            form: _this.formId,
            callBack: closeModalCallBack
        })
      }
    });

    function closeModalCallBack() {
        clearValidationToast();
        $modalEl.remove();
        $(document).trigger('sprout:task-updated');
    };

    // 削除ボタンクリック
    $(_this.deleteBtnId).off('click.modal').on('click.modal', function() {
      var id = $(_this.itemId).val();

      sprout.message.confirmExec({
        messageId: 'WARN001',
        title: '削除確認',
        onOk: function() {
          sprout.util.sendForm({
            url: '/task/delete',
            data: {id: id},
            callBack: function() {
              closeModalCallBack();
              sprout.message.toast({
                message: '削除が完了しました',
                type: 'success'
              });
            }
          });
        }
      });
    });

    const $tagEl = $modalEl.find('.sprout-tag-mount');
    const itemId = $(_this.itemId).val();

    if ($tagEl.length) {
      $tagEl.each(function() {
        if ($(this).data('mounted')) return;

        sprout.tags.mount({
          el: this,
          itemId: itemId || null,
          presetTags: (itemId ? [] : (options.presetTags || [])),
          readonly: $(this).data('readonly') === true
        });

        $(this).data('mounted', true);
      });
    }
  }

  /**
   * 日付ピッカー初期化
   */
  function initDatePicker() {

    if ($(_this.deadlineId).length && !$(_this.deadlineId)[0]._flatpickr) {
      flatpickr($(_this.deadlineId)[0], {
        locale: 'ja',
        dateFormat: 'Y/m/d',
        allowInput: true
      });
    }

    // アイコンクリックでopen
    $(_this.deadlineIconId).off('click.modal')
      .on('click.modal', function () {
        $(_this.deadlineId).focus();
      });
  }

  return {
    init: init
  };

})();
