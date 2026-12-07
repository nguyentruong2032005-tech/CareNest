<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body class="min-h-screen flex flex-col ${sessionScope.easyMode ? 'easy-mode' : ''}">
  <%@ include file="/WEB-INF/jspf/navbar.jspf" %>

  <main class="flex-1 max-w-6xl w-full mx-auto px-4 py-8 space-y-6">
    <div class="flex flex-wrap items-center justify-between gap-4">
      <div>
        <h1 class="text-2xl font-extrabold text-slate-900">Smartwatch &amp; An toàn</h1>
        <p class="text-sm text-slate-500">Theo dõi nhịp tim, SpO2, phát hiện té ngã và gửi tín hiệu SOS nhanh.</p>
      </div>
      <button type="button" class="px-5 py-3 rounded-2xl bg-rose-600 hover:bg-rose-700 text-white font-bold shadow-md transition inline-flex items-center gap-2">
        <i class="fa-solid fa-bell"></i> GỬI TÍN HIỆU SOS KHẨN CẤP
      </button>
    </div>

    <div class="grid sm:grid-cols-3 gap-4">
      <div class="bg-white rounded-2xl border border-slate-200 p-5 shadow-sm">
        <div class="text-xs font-semibold text-slate-500">Nhịp tim hiện tại</div>
        <div class="text-3xl font-extrabold text-rose-600 mt-1">-- <span class="text-sm font-medium text-slate-500">bpm</span></div>
      </div>
      <div class="bg-white rounded-2xl border border-slate-200 p-5 shadow-sm">
        <div class="text-xs font-semibold text-slate-500">Nồng độ Oxy (SpO2)</div>
        <div class="text-3xl font-extrabold text-brand-600 mt-1">-- <span class="text-sm font-medium text-slate-500">%</span></div>
      </div>
      <div class="bg-white rounded-2xl border border-slate-200 p-5 shadow-sm">
        <div class="text-xs font-semibold text-slate-500">Trạng thái thiết bị</div>
        <div class="text-lg font-bold text-slate-700 mt-2">Chưa kết nối đồng hồ</div>
      </div>
    </div>
  </main>

  <%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
