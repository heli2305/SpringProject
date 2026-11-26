<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/commons/taglib.jsp"%>
<nav class="navbar navbar-expand-lg navbar-light bg-white border-bottom shadow-sm">
  <div class="container">
    <a class="navbar-brand font-weight-bold text-primary" href="${pageContext.request.contextPath}/">
      <i class="fas fa-layer-group mr-1"></i> SpringProject
    </a>
    <button class="navbar-toggler" type="button" data-toggle="collapse" data-target="#webTopbarNav"
            aria-controls="webTopbarNav" aria-expanded="false" aria-label="Toggle navigation">
      <span class="navbar-toggler-icon"></span>
    </button>

    <div class="collapse navbar-collapse" id="webTopbarNav">
      <ul class="navbar-nav mr-auto">
        <li class="nav-item">
          <a class="nav-link font-weight-bold" href="${pageContext.request.contextPath}/">Trang chủ</a>
        </li>
        <c:if test="${sessionScope.account != null and sessionScope.account.roleid == 1}">
          <li class="nav-item">
            <a class="nav-link font-weight-bold text-danger" href="${pageContext.request.contextPath}/admin/home">
              <i class="fas fa-user-shield mr-1"></i>Quản trị
            </a>
          </li>
          <li class="nav-item">
            <a class="nav-link font-weight-bold" href="${pageContext.request.contextPath}/admin/categories/searchpaginated">
              Quản lý Danh mục
            </a>
          </li>
        </c:if>
      </ul>

      <div class="navbar-nav ml-auto align-items-lg-center">
        <c:choose>
          <c:when test="${sessionScope.account == null}">
            <a class="nav-link text-primary font-weight-bold" href="${pageContext.request.contextPath}/login">Đăng nhập</a>
            <a class="btn btn-primary btn-sm ml-lg-2" href="${pageContext.request.contextPath}/register">Đăng ký</a>
          </c:when>
          <c:otherwise>
            <img src="${pageContext.request.contextPath}/static/templates/sb-admin-2/img/undraw_profile.svg"
                 alt="Avatar" class="rounded-circle mr-2"
                 style="width: 28px; height: 28px; object-fit: cover;">
            <span class="small mr-3 text-dark">
              Xin chào, <strong><c:out value="${not empty sessionScope.account.fullName ? sessionScope.account.fullName : sessionScope.account.userName}"/></strong>
            </span>
            <a class="btn btn-outline-danger btn-sm" href="${pageContext.request.contextPath}/logout">Đăng xuất</a>
          </c:otherwise>
        </c:choose>
      </div>
    </div>
  </div>
</nav>
