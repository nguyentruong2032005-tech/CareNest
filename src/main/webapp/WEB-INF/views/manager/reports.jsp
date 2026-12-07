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
      <h1 class="text-2xl font-extrabold text-slate-900">Báo cáo &amp; Thống kê vận hành</h1>
      <p class="text-sm text-slate-500">Tổng quan doanh thu, số lượng ca chăm sóc và chỉ số chất lượng dịch vụ.</p>
    </div>

    <div class="grid sm:grid-cols-2 lg:grid-cols-4 gap-4">
      <div class="bg-white rounded-2xl border border-slate-200 p-5 shadow-sm">
        <div class="text-xs font-semibold text-slate-500">Tổng ca chăm sóc</div>
        <div class="text-2xl font-extrabold text-slate-900 mt-1">0</div>
      </div>
      <div class="bg-white rounded-2xl border border-slate-200 p-5 shadow-sm">
        <div class="text-xs font-semibold text-slate-500">Doanh thu tháng</div>
        <div class="text-2xl font-extrabold text-brand-700 mt-1">0đ</div>
      </div>
      <div class="bg-white rounded-2xl border border-slate-200 p-5 shadow-sm">
        <div class="text-xs font-semibold text-slate-500">Điều dưỡng hoạt động</div>
        <div class="text-2xl font-extrabold text-emerald-600 mt-1">0</div>
      </div>
      <div class="bg-white rounded-2xl border border-slate-200 p-5 shadow-sm">
        <div class="text-xs font-semibold text-slate-500">Đánh giá trung bình</div>
        <div class="text-2xl font-extrabold text-amber-500 mt-1">5.0 <i class="fa-solid fa-star text-base"></i></div>
      </div>
    </div>
  </main>

  <%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
