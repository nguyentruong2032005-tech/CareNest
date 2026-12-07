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
    <div>
      <h1 class="text-2xl font-extrabold text-slate-900">Trung tâm Cảnh báo SOS</h1>
      <p class="text-sm text-slate-500">Tiếp nhận, gọi xác minh và điều phối hỗ trợ khẩn cấp cho người cao tuổi.</p>
    </div>

    <div class="bg-white rounded-3xl border border-slate-200 p-6 shadow-sm text-center py-12 text-slate-500">
      <div class="w-16 h-16 rounded-2xl bg-emerald-50 text-emerald-600 flex items-center justify-center mx-auto mb-3">
        <i class="fa-solid fa-shield-heart text-2xl"></i>
      </div>
      <p class="font-semibold text-slate-700">Hiện không có cảnh báo SOS mới</p>
      <p class="text-sm mt-1">Hệ thống đang giám sát liên tục các tín hiệu từ thiết bị Smartwatch.</p>
    </div>
  </main>

  <%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
