<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/commons/taglib.jsp"%>
<nav class="navbar navbar-expand navbar-light bg-white topbar mb-4 static-top shadow">
  <button id="sidebarToggleTop" class="btn btn-link d-md-none rounded-circle mr-3">
    <i class="fa fa-bars"></i>
  </button>

  <ul class="navbar-nav ml-auto">
    <li class="nav-item dropdown no-arrow">
      <a class="nav-link dropdown-toggle" href="#" id="userDropdown" role="button"
         data-toggle="dropdown" aria-haspopup="true" aria-expanded="false">
        <span class="mr-2 d-none d-lg-inline text-gray-600 small">
          Xin chào, <strong><c:out value="${not empty sessionScope.account.fullName ? sessionScope.account.fullName : 'Admin'}"/></strong>
        </span>
        <c:set var="adminAvatarUrl" value="${pageContext.request.contextPath}/static/templates/sb-admin-2/img/undraw_profile.svg"/>
        <c:if test="${not empty sessionScope.account.avatar and sessionScope.account.avatar ne 'avata.png' and sessionScope.account.avatar ne 'avatar.png'}">
          <c:choose>
            <c:when test="${fn:startsWith(sessionScope.account.avatar, 'http://') or fn:startsWith(sessionScope.account.avatar, 'https://')}">
              <c:set var="adminAvatarUrl" value="${sessionScope.account.avatar}"/>
            </c:when>
            <c:otherwise>
              <c:url value="/image" var="adminAvatarUrl">
                <c:param name="fname" value="${sessionScope.account.avatar}"/>
              </c:url>
            </c:otherwise>
          </c:choose>
        </c:if>
        <img class="img-profile rounded-circle"
             src="${adminAvatarUrl}"
             style="object-fit: cover;"
             alt="Avatar">
      </a>
      <div class="dropdown-menu dropdown-menu-right shadow animated--grow-in" aria-labelledby="userDropdown">
        <a class="dropdown-item" href="<c:url value='/'/>">
          <i class="fas fa-home fa-sm fa-fw mr-2 text-gray-400"></i>
          Trang chủ
        </a>
        <div class="dropdown-divider"></div>
        <a class="dropdown-item" href="#" data-toggle="modal" data-target="#logoutModal">
          <i class="fas fa-sign-out-alt fa-sm fa-fw mr-2 text-gray-400"></i>
          Đăng xuất
        </a>
      </div>
    </li>
  </ul>
</nav>
