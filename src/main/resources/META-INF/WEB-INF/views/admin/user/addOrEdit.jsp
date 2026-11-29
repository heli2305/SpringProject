<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/commons/taglib.jsp"%>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>${isEdit ? 'Cập nhật người dùng' : 'Thêm người dùng mới'}</title>
</head>
<body>
  <div class="d-sm-flex align-items-center justify-content-between mb-4">
    <h1 class="h3 mb-0 text-gray-800">${isEdit ? 'Cập nhật người dùng' : 'Thêm người dùng mới'}</h1>
    <a class="btn btn-secondary btn-sm" href="<c:url value='/admin/users/searchpaginated'/>">
      <i class="fas fa-arrow-left mr-1"></i> Quay lại danh sách
    </a>
  </div>

  <div class="card shadow mb-4" style="max-width: 720px;">
    <div class="card-body">
      <c:if test="${not empty alert}">
        <div class="alert alert-danger"><c:out value="${alert}"/></div>
      </c:if>

      <form action="<c:url value='/admin/users/saveOrUpdate'/>" method="post" enctype="multipart/form-data">
        <c:if test="${user.id != null}">
          <input type="hidden" name="id" value="${user.id}"/>
        </c:if>

        <div class="form-row">
          <div class="form-group col-md-6">
            <label class="font-weight-bold" for="userName">Tài khoản <span class="text-danger">*</span></label>
            <input type="text" class="form-control" id="userName" name="userName"
                   value="<c:out value='${user.userName}'/>" required/>
          </div>
          <div class="form-group col-md-6">
            <label class="font-weight-bold" for="fullName">Họ tên <span class="text-danger">*</span></label>
            <input type="text" class="form-control" id="fullName" name="fullName"
                   value="<c:out value='${user.fullName}'/>" required/>
          </div>
        </div>

        <div class="form-row">
          <div class="form-group col-md-6">
            <label class="font-weight-bold" for="email">Email <span class="text-danger">*</span></label>
            <input type="email" class="form-control" id="email" name="email"
                   value="<c:out value='${user.email}'/>" required/>
          </div>
          <div class="form-group col-md-6">
            <label class="font-weight-bold" for="phone">Số điện thoại</label>
            <input type="text" class="form-control" id="phone" name="phone"
                   value="<c:out value='${user.phone}'/>" pattern="[0-9]{9,11}"
                   placeholder="9-11 chữ số"/>
          </div>
        </div>

        <div class="form-row">
          <div class="form-group col-md-6">
            <label class="font-weight-bold" for="passWord">
              Mật khẩu
              <c:if test="${!isEdit}"><span class="text-danger">*</span></c:if>
            </label>
            <input type="password" class="form-control" id="passWord" name="passWord"
                   minlength="6" ${isEdit ? '' : 'required'}
                   placeholder="${isEdit ? 'Để trống nếu giữ mật khẩu cũ' : 'Tối thiểu 6 ký tự'}"/>
          </div>
          <div class="form-group col-md-6">
            <label class="font-weight-bold" for="roleid">Vai trò</label>
            <select class="form-control" id="roleid" name="roleid">
              <option value="5" ${user.roleid == 5 ? 'selected' : ''}>User (Người dùng)</option>
              <option value="2" ${user.roleid == 2 ? 'selected' : ''}>Manager (Quản lý)</option>
              <option value="1" ${user.roleid == 1 ? 'selected' : ''}>Admin (Quản trị)</option>
            </select>
          </div>
        </div>

        <div class="form-group">
          <label class="font-weight-bold d-block">Trạng thái</label>
          <div class="custom-control custom-radio custom-control-inline">
            <input class="custom-control-input" type="radio" id="uston" name="status" value="1" ${user.status == 1 ? 'checked' : ''}/>
            <label class="custom-control-label cursor-pointer" for="uston">Hoạt động</label>
          </div>
          <div class="custom-control custom-radio custom-control-inline">
            <input class="custom-control-input" type="radio" id="ustoff" name="status" value="0" ${user.status != 1 ? 'checked' : ''}/>
            <label class="custom-control-label cursor-pointer" for="ustoff">Khóa</label>
          </div>
        </div>

        <div class="form-group">
          <label class="font-weight-bold" for="avatar">Link ảnh đại diện</label>
          <input type="text" class="form-control image-url-input" id="avatar" name="avatar"
                 data-preview="#userAvatarPreview"
                 value="<c:out value='${user.avatar}'/>"
                 placeholder="https://... hoặc để trống nếu tải tệp lên"/>
        </div>

        <c:set var="hasCustomAvatar" value="${not empty user.avatar and user.avatar ne 'avata.png' and user.avatar ne 'avatar.png'}"/>
        <c:if test="${hasCustomAvatar}">
          <c:choose>
            <c:when test="${fn:startsWith(user.avatar, 'http://') or fn:startsWith(user.avatar, 'https://')}">
              <c:set var="avatarPreviewUrl" value="${user.avatar}"/>
            </c:when>
            <c:otherwise>
              <c:url value="/image" var="avatarPreviewUrl">
                <c:param name="fname" value="${user.avatar}"/>
              </c:url>
            </c:otherwise>
          </c:choose>
        </c:if>

        <div class="form-group preview-box ${hasCustomAvatar ? '' : 'd-none'}">
          <label class="d-block small text-muted">Xem trước ảnh đại diện:</label>
          <img id="userAvatarPreview" src="${hasCustomAvatar ? avatarPreviewUrl : ''}" alt="Avatar"
               class="rounded-circle border" style="width: 72px; height: 72px; object-fit: cover;"/>
        </div>

        <div class="form-group">
          <label class="font-weight-bold" for="avatarFile">Upload ảnh đại diện (tùy chọn)</label>
          <div class="custom-file">
            <input type="file" class="custom-file-input" id="avatarFile" name="avatarFile"
                   accept="image/*" data-preview="#userAvatarPreview"/>
            <label class="custom-file-label" for="avatarFile">Chọn tệp ảnh đại diện...</label>
          </div>
        </div>

        <button type="submit" class="btn btn-primary">
          <i class="fas fa-save mr-1"></i> ${isEdit ? 'Cập nhật' : 'Thêm mới'}
        </button>
        <a class="btn btn-light ml-2" href="<c:url value='/admin/users/searchpaginated'/>">Hủy</a>
      </form>
    </div>
  </div>
</body>
</html>
