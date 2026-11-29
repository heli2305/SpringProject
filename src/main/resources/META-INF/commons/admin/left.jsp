<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/commons/taglib.jsp"%>
<c:set var="currentUri" value="${not empty requestScope['jakarta.servlet.forward.request_uri'] ? requestScope['jakarta.servlet.forward.request_uri'] : pageContext.request.requestURI}"/>
<c:set var="isDashboard" value="${fn:contains(currentUri, '/admin/home')}"/>
<c:set var="isCategory" value="${fn:contains(currentUri, '/admin/categories')}"/>
<c:set var="isUser" value="${fn:contains(currentUri, '/admin/users')}"/>

<ul class="navbar-nav bg-gradient-primary sidebar sidebar-dark accordion" id="accordionSidebar">
  <a class="sidebar-brand d-flex align-items-center justify-content-center" href="<c:url value='/admin/home'/>">
    <div class="sidebar-brand-icon rotate-n-15">
      <i class="fas fa-layer-group"></i>
    </div>
    <div class="sidebar-brand-text mx-3">Spring <sup>Admin</sup></div>
  </a>

  <hr class="sidebar-divider my-0">

  <li class="nav-item ${isDashboard ? 'active' : ''}">
    <a class="nav-link" href="<c:url value='/admin/home'/>">
      <i class="fas fa-fw fa-tachometer-alt"></i>
      <span>Dashboard</span>
    </a>
  </li>

  <hr class="sidebar-divider">

  <div class="sidebar-heading">Quản lý hệ thống</div>

  <li class="nav-item ${isCategory ? 'active' : ''}">
    <a class="nav-link" href="<c:url value='/admin/categories/searchpaginated'/>">
      <i class="fas fa-fw fa-folder"></i>
      <span>Quản lý Danh mục</span>
    </a>
  </li>

  <li class="nav-item ${isUser ? 'active' : ''}">
    <a class="nav-link" href="<c:url value='/admin/users/searchpaginated'/>">
      <i class="fas fa-fw fa-users"></i>
      <span>Quản lý Người dùng</span>
    </a>
  </li>

  <hr class="sidebar-divider">

  <li class="nav-item">
    <a class="nav-link" href="<c:url value='/'/>">
      <i class="fas fa-fw fa-home"></i>
      <span>Trang chủ Web</span>
    </a>
  </li>

  <hr class="sidebar-divider d-none d-md-block">

  <div class="text-center d-none d-md-inline">
    <button class="rounded-circle border-0" id="sidebarToggle"></button>
  </div>
</ul>
