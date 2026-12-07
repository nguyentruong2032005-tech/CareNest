<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body class="min-h-screen flex flex-col ${sessionScope.easyMode ? 'easy-mode' : ''}">
  <%@ include file="/WEB-INF/jspf/navbar.jspf" %>

  <main class="flex-1 max-w-5xl w-full mx-auto px-4 py-8 space-y-6">
    <div class="flex flex-wrap items-center justify-between gap-4">
      <div>
        <h1 class="text-2xl font-extrabold text-slate-900">Danh bạ khẩn cấp SOS</h1>
        <p class="text-sm text-slate-500">Thiết lập danh sách người liên hệ ưu tiên khi có cảnh báo khẩn cấp.</p>
      </div>
      <button type="button" class="px-4 py-2.5 rounded-xl bg-rose-600 hover:bg-rose-700 text-white text-sm font-semibold shadow-sm transition inline-flex items-center gap-2">
        <i class="fa-solid fa-user-plus"></i> Thêm liên hệ SOS
      </button>
    </div>

    <div class="bg-white rounded-3xl border border-slate-200 p-6 shadow-sm">
      <div class="text-center py-10 text-slate-500">
        <div class="w-14 h-14 rounded-2xl bg-rose-50 text-rose-500 flex items-center justify-center mx-auto mb-3">
          <i class="fa-solid fa-phone-volume text-xl"></i>
        </div>
        <p class="font-semibold text-slate-700">Chưa có liên hệ khẩn cấp nào</p>
        <p class="text-sm mt-1">Thêm ít nhất 1 số điện thoại người thân để hệ thống liên hệ kịp thời khi cần.</p>
      </div>
    </div>
  </main>

  <%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
