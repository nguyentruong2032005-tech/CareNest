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
      <h1 class="text-2xl font-extrabold text-slate-900">Quản lý Tài khoản Caregiver</h1>
      <p class="text-sm text-slate-500">Tạo tài khoản điều dưỡng và chọn các dịch vụ điều dưỡng có thể thực hiện.</p>
    </div>

    <c:if test="${param.created == '1'}">
      <div class="rounded-2xl bg-emerald-50 border border-emerald-200 px-4 py-3 text-sm text-emerald-800 font-medium">
        Tạo tài khoản Caregiver thành công!
      </div>
    </c:if>

    <form action="${pageContext.request.contextPath}/manager/caregivers" method="POST"
          class="bg-white rounded-3xl border border-slate-200 p-6 shadow-sm space-y-4">
      <h2 class="text-lg font-bold text-slate-900">Tạo tài khoản Caregiver mới</h2>
      <div class="grid sm:grid-cols-3 gap-4">
        <div>
          <label class="block text-xs font-semibold text-slate-600 mb-1">Họ và tên</label>
          <input type="text" name="fullName" required class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm" />
        </div>
        <div>
          <label class="block text-xs font-semibold text-slate-600 mb-1">Số điện thoại</label>
          <input type="text" name="phone" required class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm" />
        </div>
        <div>
          <label class="block text-xs font-semibold text-slate-600 mb-1">Email</label>
          <input type="email" name="email" required class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm" />
        </div>
        <div>
          <label class="block text-xs font-semibold text-slate-600 mb-1">Mật khẩu</label>
          <input type="password" name="password" required class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm" />
        </div>
        <div>
          <label class="block text-xs font-semibold text-slate-600 mb-1">Số năm kinh nghiệm</label>
          <input type="number" name="experienceYears" min="0" value="1" required class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm" />
        </div>
        <div>
          <label class="block text-xs font-semibold text-slate-600 mb-1">Số chứng chỉ hành nghề</label>
          <input type="text" name="licenseNumber" required class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm" />
        </div>
        <div>
          <label class="block text-xs font-semibold text-slate-600 mb-1">Ngày hết hạn chứng chỉ</label>
          <input type="date" name="licenseExpiryDate" required class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm" />
        </div>
        <div class="sm:col-span-2">
          <label class="block text-xs font-semibold text-slate-600 mb-1">Địa chỉ cơ sở</label>
          <input type="text" name="baseAddress" required class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm" />
        </div>
      </div>

      <div>
        <label class="block text-xs font-semibold text-slate-600 mb-2">Dịch vụ Caregiver có thể làm</label>
        <div class="flex flex-wrap gap-3">
          <c:forEach var="s" items="${services}">
            <label class="inline-flex items-center gap-2 px-3 py-1.5 rounded-xl border border-slate-200 text-sm cursor-pointer">
              <input type="checkbox" name="serviceIds" value="${s.serviceId}" />
              <span>${s.serviceName}</span>
            </label>
          </c:forEach>
        </div>
      </div>

      <div class="flex justify-end">
        <button type="submit" class="px-5 py-2 rounded-xl bg-brand-600 hover:bg-brand-700 text-white text-sm font-semibold">
          <i class="fa-solid fa-user-plus mr-1"></i> Tạo Caregiver
        </button>
      </div>
    </form>

    <div class="bg-white rounded-3xl border border-slate-200 overflow-hidden shadow-sm">
      <table class="w-full text-sm text-left">
        <thead class="bg-slate-50 text-slate-600 font-semibold border-b border-slate-200">
          <tr>
            <th class="px-4 py-3">Họ tên</th>
            <th class="px-4 py-3">SĐT / Email</th>
            <th class="px-4 py-3">Kinh nghiệm</th>
            <th class="px-4 py-3">Dịch vụ đảm nhận</th>
            <th class="px-4 py-3">Đánh giá</th>
          </tr>
        </thead>
        <tbody class="divide-y divide-slate-100">
          <c:forEach var="cg" items="${caregivers}">
            <tr>
              <td class="px-4 py-3 font-semibold text-slate-900">${cg.fullName}</td>
              <td class="px-4 py-3">${cg.phone} / ${cg.email}</td>
              <td class="px-4 py-3">${cg.experienceYears} năm</td>
              <td class="px-4 py-3">${cg.services}</td>
              <td class="px-4 py-3">${cg.ratingAvg} (${cg.totalReviews})</td>
            </tr>
          </c:forEach>
        </tbody>
      </table>
    </div>
  </main>

  <%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
