<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/commons/taglib.jsp"%>
<c:set var="currentUri" value="${not empty requestScope['jakarta.servlet.forward.request_uri'] ? requestScope['jakarta.servlet.forward.request_uri'] : pageContext.request.requestURI}"/>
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
        <li class="nav-item ${currentUri == '/' or fn:endsWith(currentUri, '/home') ? 'active' : ''}">
          <a class="nav-link font-weight-bold" href="${pageContext.request.contextPath}/">
            <i class="fas fa-home mr-1"></i>Trang chủ
          </a>
        </li>
        <c:if test="${sessionScope.account != null and sessionScope.account.roleid == 1}">
          <li class="nav-item">
            <a class="nav-link font-weight-bold text-primary" href="${pageContext.request.contextPath}/admin/home">
              <i class="fas fa-user-shield mr-1"></i>Vào Quản trị
            </a>
          </li>
        </c:if>
      </ul>

      <ul class="navbar-nav ml-auto align-items-lg-center">
        <c:choose>
          <c:when test="${sessionScope.account == null}">
            <li class="nav-item">
              <a class="nav-link text-primary font-weight-bold" href="${pageContext.request.contextPath}/login">Đăng nhập</a>
            </li>
            <li class="nav-item">
              <a class="btn btn-primary btn-sm ml-lg-2" href="${pageContext.request.contextPath}/register">Đăng ký</a>
            </li>
          </c:when>
          <c:otherwise>
            <c:set var="navAvatarUrl" value="${pageContext.request.contextPath}/static/templates/sb-admin-2/img/undraw_profile.svg"/>
            <c:if test="${not empty sessionScope.account.avatar and sessionScope.account.avatar ne 'avata.png' and sessionScope.account.avatar ne 'avatar.png'}">
              <c:choose>
                <c:when test="${fn:startsWith(sessionScope.account.avatar, 'http://') or fn:startsWith(sessionScope.account.avatar, 'https://')}">
                  <c:set var="navAvatarUrl" value="${sessionScope.account.avatar}"/>
                </c:when>
                <c:otherwise>
                  <c:url value="/image" var="navAvatarUrl">
                    <c:param name="fname" value="${sessionScope.account.avatar}"/>
                  </c:url>
                </c:otherwise>
              </c:choose>
            </c:if>
            <li class="nav-item dropdown no-arrow">
              <a class="nav-link dropdown-toggle d-flex align-items-center" href="#" id="webUserDropdown" role="button"
                 data-toggle="dropdown" aria-haspopup="true" aria-expanded="false">
                <img src="${navAvatarUrl}" alt="Avatar" class="rounded-circle border mr-2"
                     style="width: 30px; height: 30px; object-fit: cover;">
                <span class="small text-dark">
                  <strong><c:out value="${not empty sessionScope.account.fullName ? sessionScope.account.fullName : sessionScope.account.userName}"/></strong>
                </span>
              </a>
              <div class="dropdown-menu dropdown-menu-right shadow animated--grow-in" aria-labelledby="webUserDropdown">
                <c:if test="${sessionScope.account.roleid == 1}">
                  <a class="dropdown-item" href="<c:url value='/admin/home'/>">
                    <i class="fas fa-user-shield fa-sm fa-fw mr-2 text-primary"></i>
                    Trang Quản trị
                  </a>
                  <div class="dropdown-divider"></div>
                </c:if>
                <a class="dropdown-item text-danger" href="<c:url value='/logout'/>">
                  <i class="fas fa-sign-out-alt fa-sm fa-fw mr-2"></i>
                  Đăng xuất
                </a>
              </div>
            </li>
          </c:otherwise>
        </c:choose>
      </ul>
    </div>
  </div>
</nav>
