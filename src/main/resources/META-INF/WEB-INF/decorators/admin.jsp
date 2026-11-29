<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/commons/taglib.jsp"%>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="utf-8">
  <meta http-equiv="X-UA-Compatible" content="IE=edge">
  <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">
  <title><sitemesh:write property="title" default="Quản trị - SpringProject"/></title>

  <link href="${pageContext.request.contextPath}/static/templates/sb-admin-2/vendor/fontawesome-free/css/all.min.css" rel="stylesheet" type="text/css">
  <link href="${pageContext.request.contextPath}/static/templates/sb-admin-2/css/sb-admin-2.min.css" rel="stylesheet">
  <link href="${pageContext.request.contextPath}/static/css/custom.css" rel="stylesheet">

  <sitemesh:write property="head"/>
</head>
<body id="page-top">
  <div id="wrapper">
    <jsp:include page="/commons/admin/left.jsp"/>

    <div id="content-wrapper" class="d-flex flex-column">
      <div id="content">
        <jsp:include page="/commons/admin/header.jsp"/>

        <div class="container-fluid">
          <sitemesh:write property="body"/>
        </div>
      </div>

      <jsp:include page="/commons/admin/footer.jsp"/>
    </div>
  </div>

  <a class="scroll-to-top rounded" href="#page-top">
    <i class="fas fa-angle-up"></i>
  </a>

  <!-- Logout Modal -->
  <div class="modal fade" id="logoutModal" tabindex="-1" role="dialog" aria-labelledby="logoutModalLabel" aria-hidden="true">
    <div class="modal-dialog" role="document">
      <div class="modal-content">
        <div class="modal-header">
          <h5 class="modal-title" id="logoutModalLabel">Xác nhận đăng xuất</h5>
          <button class="close" type="button" data-dismiss="modal" aria-label="Close">
            <span aria-hidden="true">&times;</span>
          </button>
        </div>
        <div class="modal-body">Bạn có chắc chắn muốn đăng xuất khỏi hệ thống không?</div>
        <div class="modal-footer">
          <button class="btn btn-secondary btn-sm" type="button" data-dismiss="modal">Hủy</button>
          <a class="btn btn-primary btn-sm" href="<c:url value='/logout'/>">Đăng xuất</a>
        </div>
      </div>
    </div>
  </div>

  <!-- Delete Confirmation Modal -->
  <div class="modal fade" id="deleteConfirmModal" tabindex="-1" role="dialog" aria-labelledby="deleteModalLabel" aria-hidden="true">
    <div class="modal-dialog" role="document">
      <div class="modal-content">
        <div class="modal-header">
          <h5 class="modal-title" id="deleteModalLabel">Xác nhận xóa</h5>
          <button class="close" type="button" data-dismiss="modal" aria-label="Close">
            <span aria-hidden="true">&times;</span>
          </button>
        </div>
        <div class="modal-body" id="deleteConfirmMessage">Bạn có chắc chắn muốn xóa mục này không?</div>
        <div class="modal-footer">
          <button class="btn btn-secondary btn-sm" type="button" data-dismiss="modal">Hủy</button>
          <a class="btn btn-danger btn-sm" id="deleteConfirmBtn" href="#">Xóa</a>
        </div>
      </div>
    </div>
  </div>

  <script src="${pageContext.request.contextPath}/static/templates/sb-admin-2/vendor/jquery/jquery.min.js"></script>
  <script src="${pageContext.request.contextPath}/static/templates/sb-admin-2/vendor/bootstrap/js/bootstrap.bundle.min.js"></script>
  <script src="${pageContext.request.contextPath}/static/templates/sb-admin-2/vendor/jquery-easing/jquery.easing.min.js"></script>
  <script src="${pageContext.request.contextPath}/static/templates/sb-admin-2/js/sb-admin-2.min.js"></script>
  <script>
    $(document).on('click', '.btn-confirm-delete', function (e) {
      e.preventDefault();
      var url = $(this).data('delete-url');
      var itemName = $(this).data('item-name');
      $('#deleteConfirmMessage').text(
        itemName ? 'Bạn có chắc chắn muốn xóa "' + itemName + '" không?' : 'Bạn có chắc chắn muốn xóa mục này không?'
      );
      $('#deleteConfirmBtn').attr('href', url);
      $('#deleteConfirmModal').modal('show');
    });

    $(document).on('change', '.custom-file-input[data-preview]', function () {
      var file = this.files && this.files[0];
      var previewSelector = $(this).data('preview');
      if (file) {
        $(this).next('.custom-file-label').text(file.name);
        var reader = new FileReader();
        reader.onload = function (ev) {
          $(previewSelector).attr('src', ev.target.result).closest('.preview-box').removeClass('d-none');
        };
        reader.readAsDataURL(file);
      }
    });

    $(document).on('input', '.image-url-input[data-preview]', function () {
      var val = $.trim($(this).val());
      var previewSelector = $(this).data('preview');
      if (val && (val.indexOf('http://') === 0 || val.indexOf('https://') === 0)) {
        $(previewSelector).attr('src', val).closest('.preview-box').removeClass('d-none');
      }
    });
  </script>
</body>
</html>
