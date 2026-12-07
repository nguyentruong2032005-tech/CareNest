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
    <div>
      <h1 class="text-2xl font-extrabold text-slate-900">Cấu hình ngưỡng cảnh báo</h1>
      <p class="text-sm text-slate-500">Thiết lập ngưỡng nhịp tim, SpO2 và quy tắc tự động kích hoạt cảnh báo SOS.</p>
    </div>

    <div class="bg-white rounded-3xl border border-slate-200 p-6 shadow-sm space-y-4">
      <div class="grid sm:grid-cols-2 gap-4">
        <div>
          <label class="block text-sm font-semibold text-slate-700 mb-1">Nhịp tim tối thiểu (bpm)</label>
          <input type="number" value="50" class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm" />
        </div>
        <div>
          <label class="block text-sm font-semibold text-slate-700 mb-1">Nhịp tim tối đa (bpm)</label>
          <input type="number" value="120" class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm" />
        </div>
      </div>
      <div class="pt-2">
        <button type="button" class="px-5 py-2.5 rounded-xl bg-brand-600 hover:bg-brand-700 text-white text-sm font-semibold shadow-sm transition">
          Lưu cấu hình
        </button>
      </div>
    </div>
  </main>

  <%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
