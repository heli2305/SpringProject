<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/commons/taglib.jsp"%>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="utf-8">
  <meta http-equiv="X-UA-Compatible" content="IE=edge">
  <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">
  <title><sitemesh:write property="title" default="Tài khoản - SpringProject"/></title>

  <link href="${pageContext.request.contextPath}/static/templates/sb-admin-2/vendor/fontawesome-free/css/all.min.css" rel="stylesheet" type="text/css">
  <link href="${pageContext.request.contextPath}/static/templates/sb-admin-2/css/sb-admin-2.min.css" rel="stylesheet">
  <link href="${pageContext.request.contextPath}/static/css/custom.css" rel="stylesheet">

  <sitemesh:write property="head"/>
</head>
<body>
  <div class="auth-wrapper">
    <sitemesh:write property="body"/>
  </div>

  <script src="${pageContext.request.contextPath}/static/templates/sb-admin-2/vendor/jquery/jquery.min.js"></script>
  <script src="${pageContext.request.contextPath}/static/templates/sb-admin-2/vendor/bootstrap/js/bootstrap.bundle.min.js"></script>
  <script>
    $(document).on('click', '.toggle-password', function () {
      var target = $($(this).data('target'));
      var icon = $(this).find('i');
      if (target.attr('type') === 'password') {
        target.attr('type', 'text');
        icon.removeClass('fa-eye').addClass('fa-eye-slash');
      } else {
        target.attr('type', 'password');
        icon.removeClass('fa-eye-slash').addClass('fa-eye');
      }
    });
  </script>
</body>
</html>
