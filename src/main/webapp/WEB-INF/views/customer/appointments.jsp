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
        <h1 class="text-2xl font-extrabold text-slate-900">Lịch hẹn chăm sóc</h1>
        <p class="text-sm text-slate-500">Theo dõi các ca chăm sóc đã đặt, lịch sử thanh toán và báo cáo sau ca.</p>
      </div>
      <a href="${pageContext.request.contextPath}/customer/booking"
         class="px-4 py-2.5 rounded-xl bg-brand-600 hover:bg-brand-700 text-white text-sm font-semibold shadow-sm transition inline-flex items-center gap-2">
        <i class="fa-solid fa-calendar-plus"></i> Đặt lịch mới
      </a>
    </div>

    <div class="bg-white rounded-3xl border border-slate-200 p-6 shadow-sm">
      <div class="flex flex-wrap gap-2 mb-5 border-b border-slate-100 pb-4">
        <span class="px-3.5 py-1.5 rounded-full text-xs font-semibold bg-brand-50 text-brand-700 border border-brand-200">Tất cả lịch hẹn</span>
        <span class="px-3.5 py-1.5 rounded-full text-xs font-semibold bg-slate-100 text-slate-600">Chờ xác nhận</span>
        <span class="px-3.5 py-1.5 rounded-full text-xs font-semibold bg-slate-100 text-slate-600">Đang thực hiện</span>
        <span class="px-3.5 py-1.5 rounded-full text-xs font-semibold bg-slate-100 text-slate-600">Hoàn thành</span>
      </div>

      <div class="text-center py-12 text-slate-500">
        <div class="w-16 h-16 rounded-2xl bg-slate-100 text-slate-400 flex items-center justify-center mx-auto mb-3">
          <i class="fa-solid fa-calendar-check text-2xl"></i>
        </div>
        <p class="font-semibold text-slate-700">Chưa có lịch hẹn nào được hiển thị</p>
        <p class="text-sm mt-1">Hãy đặt lịch chăm sóc mới để tìm điều dưỡng phù hợp nhất.</p>
      </div>
    </div>
  </main>

  <%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
