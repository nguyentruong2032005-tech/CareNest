<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body class="min-h-screen flex flex-col ${sessionScope.easyMode ? 'easy-mode' : ''}">
  <%@ include file="/WEB-INF/jspf/navbar.jspf" %>

  <main class="flex-1 max-w-7xl w-full mx-auto px-4 py-8 space-y-6">
    <div class="flex flex-wrap items-center justify-between gap-4">
      <div>
        <h1 class="text-2xl font-extrabold text-slate-900">Dịch vụ, SOP &amp; Tiêu chí</h1>
        <p class="text-sm text-slate-500">Quản lý danh mục gói dịch vụ, quy trình chuẩn SOP và tiêu chí đánh giá.</p>
      </div>
      <button type="button" class="px-4 py-2.5 rounded-xl bg-brand-600 hover:bg-brand-700 text-white text-sm font-semibold shadow-sm transition">
        <i class="fa-solid fa-plus mr-1"></i> Thêm dịch vụ
      </button>
    </div>

    <div class="bg-white rounded-3xl border border-slate-200 p-6 shadow-sm text-center py-12 text-slate-500">
      <p class="font-semibold text-slate-700">Danh mục dịch vụ đang được cập nhật</p>
      <p class="text-sm mt-1">Thêm mới hoặc chỉnh sửa các gói dịch vụ chăm sóc tại nhà.</p>
    </div>
  </main>

  <%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
