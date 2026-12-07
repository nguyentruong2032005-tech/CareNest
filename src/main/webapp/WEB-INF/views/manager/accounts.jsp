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
        <h1 class="text-2xl font-extrabold text-slate-900">Quản lý Nhân sự &amp; Điều dưỡng</h1>
        <p class="text-sm text-slate-500">Quản lý tài khoản nhân viên CSKH, điều dưỡng và trạng thái hoạt động.</p>
      </div>
      <button type="button" class="px-4 py-2.5 rounded-xl bg-brand-600 hover:bg-brand-700 text-white text-sm font-semibold shadow-sm transition">
        <i class="fa-solid fa-user-plus mr-1"></i> Thêm nhân sự
      </button>
    </div>

    <div class="bg-white rounded-3xl border border-slate-200 p-6 shadow-sm text-center py-12 text-slate-500">
      <p class="font-semibold text-slate-700">Danh sách nhân sự &amp; điều dưỡng</p>
      <p class="text-sm mt-1">Dữ liệu tài khoản sẽ được hiển thị và quản lý tại đây.</p>
    </div>
  </main>

  <%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
