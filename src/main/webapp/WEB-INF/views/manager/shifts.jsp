<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body class="min-h-screen flex flex-col bg-slate-50 ${sessionScope.easyMode ? 'easy-mode' : ''}">
  <%@ include file="/WEB-INF/jspf/navbar.jspf" %>

  <main class="flex-1 w-full max-w-[1600px] mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-6">
    <!-- Header -->
    <div class="flex flex-wrap items-center justify-between gap-4">
      <div>
        <h1 class="text-2xl font-extrabold text-slate-900">Quản lý Số ca làm việc trong ngày</h1>
        <p class="text-sm text-slate-500">
          Thiết lập giới hạn số ca tối đa mỗi ngày và theo dõi phân bổ ca làm việc của Caregiver theo từng ngày.
        </p>
      </div>
      <div class="inline-flex items-center gap-2 px-4 py-2 rounded-2xl bg-white border border-slate-200 text-sm font-semibold text-slate-700 shadow-sm">
        <i class="fa-regular fa-calendar text-brand-600"></i>
        <span>Đang xem: <strong class="text-slate-900">${selectedDayLabel}, ${selectedDateDisplay}</strong></span>
      </div>
    </div>

    <!-- Thông báo -->
    <c:if test="${param.saved == '1'}">
      <div class="rounded-2xl bg-emerald-50 border border-emerald-200 px-4 py-3 text-sm text-emerald-800 font-medium flex items-center gap-2">
        <i class="fa-solid fa-circle-check"></i>
        <span>Đã lưu cấu hình giới hạn số ca làm việc trong ngày!</span>
      </div>
    </c:if>
    <c:if test="${param.toggled == '1'}">
      <div class="rounded-2xl bg-brand-50 border border-brand-200 px-4 py-3 text-sm text-brand-800 font-medium flex items-center gap-2">
        <i class="fa-solid fa-sliders"></i>
        <span>Đã cập nhật trạng thái sẵn sàng nhận ca của Caregiver.</span>
      </div>
    </c:if>
    <c:if test="${param.cancelled == '1'}">
      <div class="rounded-2xl bg-amber-50 border border-amber-200 px-4 py-3 text-sm text-amber-800 font-medium flex items-center gap-2">
        <i class="fa-solid fa-ban"></i>
        <span>Đã hủy ca đăng ký của Caregiver trong ngày.</span>
      </div>
    </c:if>

    <!-- KPI Cards -->
    <div class="grid sm:grid-cols-2 lg:grid-cols-4 gap-4">
      <div class="bg-white rounded-2xl border border-slate-200 p-5 shadow-sm">
        <div class="flex items-center justify-between">
          <div class="text-xs font-semibold text-slate-500">Tổng ca đã đăng ký (${selectedDateDisplay})</div>
          <span class="w-8 h-8 rounded-xl bg-brand-50 text-brand-600 flex items-center justify-center text-sm">
            <i class="fa-solid fa-calendar-check"></i>
          </span>
        </div>
        <div class="text-2xl font-extrabold text-slate-900 mt-2">
          ${summary.totalRegistered} <span class="text-sm font-semibold text-slate-400">/ ${rules.maxTotalPerDay} ca</span>
        </div>
      </div>

      <div class="bg-white rounded-2xl border border-slate-200 p-5 shadow-sm">
        <div class="flex items-center justify-between">
          <div class="text-xs font-semibold text-slate-500">Caregiver có ca đăng ký</div>
          <span class="w-8 h-8 rounded-xl bg-emerald-50 text-emerald-600 flex items-center justify-center text-sm">
            <i class="fa-solid fa-user-nurse"></i>
          </span>
        </div>
        <div class="text-2xl font-extrabold text-emerald-600 mt-2">
          ${summary.registeredCaregivers} <span class="text-sm font-semibold text-slate-400">/ ${caregiverStatuses.size()} người</span>
        </div>
      </div>

      <div class="bg-white rounded-2xl border border-slate-200 p-5 shadow-sm">
        <div class="flex items-center justify-between">
          <div class="text-xs font-semibold text-slate-500">Booking thực tế trong ngày</div>
          <span class="w-8 h-8 rounded-xl bg-indigo-50 text-indigo-600 flex items-center justify-center text-sm">
            <i class="fa-solid fa-briefcase-medical"></i>
          </span>
        </div>
        <div class="text-2xl font-extrabold text-indigo-600 mt-2">${summary.totalBookings} ca</div>
      </div>

      <div class="bg-white rounded-2xl border border-slate-200 p-5 shadow-sm">
        <div class="flex items-center justify-between">
          <div class="text-xs font-semibold text-slate-500">Giới hạn mỗi Caregiver/ngày</div>
          <span class="w-8 h-8 rounded-xl bg-amber-50 text-amber-600 flex items-center justify-center text-sm">
            <i class="fa-solid fa-gauge-high"></i>
          </span>
        </div>
        <div class="text-2xl font-extrabold text-amber-600 mt-2">${rules.maxPerCaregiver} ca/ngày</div>
      </div>
    </div>

    <!-- Cấu hình giới hạn ca làm việc -->
    <form action="${pageContext.request.contextPath}/manager/shifts" method="POST"
          class="bg-white rounded-3xl border border-slate-200 p-6 shadow-sm space-y-5">
      <input type="hidden" name="action" value="save_rules" />
      <input type="hidden" name="date" value="${selectedDate}" />

      <div class="flex items-center gap-2.5 border-b border-slate-100 pb-3">
        <div class="w-9 h-9 rounded-xl bg-brand-50 text-brand-600 flex items-center justify-center">
          <i class="fa-solid fa-sliders"></i>
        </div>
        <div>
          <h2 class="text-base font-bold text-slate-900">Cấu hình Hạn mức &amp; Quy tắc đăng ký ca</h2>
          <p class="text-xs text-slate-500">Áp dụng cho toàn bộ Caregiver khi đăng ký ca làm việc theo ngày hoặc trước 1 tuần</p>
        </div>
      </div>

      <div class="grid sm:grid-cols-2 lg:grid-cols-4 gap-4 items-end">
        <div>
          <label class="block text-xs font-semibold text-slate-600 mb-1">Số ca tối đa / Caregiver / ngày</label>
          <input type="number" name="maxPerCaregiver" min="1" max="10" value="${rules.maxPerCaregiver}" required
                 class="w-full rounded-xl border border-slate-300 px-3.5 py-2 text-sm focus:ring-2 focus:ring-brand-500 focus:border-brand-500" />
        </div>

        <div>
          <label class="block text-xs font-semibold text-slate-600 mb-1">Tổng số ca tối đa toàn hệ thống / ngày</label>
          <input type="number" name="maxTotalPerDay" min="1" max="500" value="${rules.maxTotalPerDay}" required
                 class="w-full rounded-xl border border-slate-300 px-3.5 py-2 text-sm focus:ring-2 focus:ring-brand-500 focus:border-brand-500" />
        </div>

        <div>
          <label class="block text-xs font-semibold text-slate-600 mb-1">Số ngày đăng ký trước tối đa (7 = 1 tuần)</label>
          <input type="number" name="maxAdvanceDays" min="0" max="14" value="${rules.maxAdvanceDays}" required
                 class="w-full rounded-xl border border-slate-300 px-3.5 py-2 text-sm focus:ring-2 focus:ring-brand-500 focus:border-brand-500" />
        </div>

        <div class="flex items-center justify-between gap-3">
          <label class="inline-flex items-center gap-2 text-sm font-medium text-slate-700 cursor-pointer">
            <input type="checkbox" name="allowAdvance" value="1" ${rules.allowAdvance ? 'checked' : ''}
                   class="rounded border-slate-300 text-brand-600 focus:ring-brand-500 w-4 h-4" />
            <span>Cho phép đăng ký trước</span>
          </label>
          <button type="submit"
                  class="px-5 py-2.5 rounded-xl bg-brand-600 hover:bg-brand-700 text-white text-sm font-semibold shadow-sm transition inline-flex items-center gap-2 shrink-0">
            <i class="fa-solid fa-floppy-disk"></i>
            <span>Lưu cấu hình</span>
          </button>
        </div>
      </div>
    </form>

    <!-- Bộ chọn ngày + Phân bổ theo khung ca -->
    <div class="bg-white rounded-3xl border border-slate-200 p-6 shadow-sm space-y-5">
      <div class="flex flex-wrap items-center justify-between gap-4">
        <div class="flex flex-wrap items-center gap-2">
          <c:forEach var="qd" items="${quickDates}">
            <a href="${pageContext.request.contextPath}/manager/shifts?date=${qd.dateStr}"
               class="px-3.5 py-2 rounded-xl text-xs font-bold border transition ${qd.selected ? 'bg-brand-600 text-white border-brand-600 shadow-sm' : 'bg-slate-50 text-slate-700 border-slate-200 hover:bg-brand-50 hover:text-brand-700'}">
              ${qd.dayLabel} (${qd.displayDate})
            </a>
          </c:forEach>
        </div>

        <form action="${pageContext.request.contextPath}/manager/shifts" method="GET" class="flex items-center gap-2">
          <input type="date" name="date" value="${selectedDate}"
                 class="rounded-xl border border-slate-300 px-3 py-1.5 text-sm" />
          <button type="submit"
                  class="px-3.5 py-1.5 rounded-xl bg-slate-800 hover:bg-slate-900 text-white text-xs font-semibold transition">
            Xem ngày
          </button>
        </form>
      </div>

      <!-- Thống kê theo khung ca -->
      <div class="grid grid-cols-2 lg:grid-cols-4 gap-3">
        <div class="rounded-2xl bg-amber-50/70 border border-amber-200 px-4 py-3 flex items-center justify-between">
          <div>
            <div class="text-xs font-bold text-amber-800">Ca Sáng (07:00–11:30)</div>
            <div class="text-lg font-extrabold text-amber-900 mt-0.5">${summary.slotCounts['MORNING']} ca</div>
          </div>
          <i class="fa-solid fa-sun text-amber-500 text-xl"></i>
        </div>
        <div class="rounded-2xl bg-sky-50/70 border border-sky-200 px-4 py-3 flex items-center justify-between">
          <div>
            <div class="text-xs font-bold text-sky-800">Ca Chiều (13:00–17:30)</div>
            <div class="text-lg font-extrabold text-sky-900 mt-0.5">${summary.slotCounts['AFTERNOON']} ca</div>
          </div>
          <i class="fa-solid fa-cloud-sun text-sky-500 text-xl"></i>
        </div>
        <div class="rounded-2xl bg-indigo-50/70 border border-indigo-200 px-4 py-3 flex items-center justify-between">
          <div>
            <div class="text-xs font-bold text-indigo-800">Ca Tối (18:00–22:00)</div>
            <div class="text-lg font-extrabold text-indigo-900 mt-0.5">${summary.slotCounts['EVENING']} ca</div>
          </div>
          <i class="fa-solid fa-moon text-indigo-500 text-xl"></i>
        </div>
        <div class="rounded-2xl bg-slate-100 border border-slate-300 px-4 py-3 flex items-center justify-between">
          <div>
            <div class="text-xs font-bold text-slate-700">Ca Đêm (22:00–06:00)</div>
            <div class="text-lg font-extrabold text-slate-900 mt-0.5">${summary.slotCounts['NIGHT']} ca</div>
          </div>
          <i class="fa-solid fa-star-and-crescent text-slate-600 text-xl"></i>
        </div>
      </div>
    </div>

    <!-- Bảng chi tiết từng Caregiver trong ngày -->
    <div class="bg-white rounded-3xl border border-slate-200 shadow-sm overflow-hidden">
      <div class="px-6 py-4 border-b border-slate-100 flex items-center justify-between">
        <h2 class="text-base font-bold text-slate-900">Chi tiết số ca của Caregiver ngày ${selectedDateDisplay}</h2>
        <span class="text-xs text-slate-500">Giới hạn: tối đa ${rules.maxPerCaregiver} ca/người</span>
      </div>

      <c:choose>
        <c:when test="${empty caregiverStatuses}">
          <div class="p-10 text-center text-slate-500 text-sm">
            Chưa có tài khoản Caregiver nào đang hoạt động.
          </div>
        </c:when>
        <c:otherwise>
          <div class="overflow-x-auto">
            <table class="w-full text-sm text-left">
              <thead class="bg-slate-50 text-xs font-bold uppercase text-slate-500 border-b border-slate-200">
                <tr>
                  <th class="px-6 py-3.5">Caregiver</th>
                  <th class="px-6 py-3.5">Số ca đăng ký</th>
                  <th class="px-6 py-3.5">Khung ca đã đăng ký</th>
                  <th class="px-6 py-3.5">Booking được giao</th>
                  <th class="px-6 py-3.5">Trạng thái nhận ca</th>
                  <th class="px-6 py-3.5 text-right">Thao tác</th>
                </tr>
              </thead>
              <tbody class="divide-y divide-slate-100">
                <c:forEach var="cg" items="${caregiverStatuses}">
                  <tr class="hover:bg-slate-50/70 transition">
                    <td class="px-6 py-4">
                      <div class="font-bold text-slate-900"><c:out value="${cg.fullName}" /></div>
                      <div class="text-xs text-slate-500"><c:out value="${cg.phone}" /> &bull; <i class="fa-solid fa-star text-amber-400"></i> ${cg.ratingAvg}</div>
                    </td>

                    <td class="px-6 py-4">
                      <div class="flex items-center gap-2">
                        <span class="px-2.5 py-1 rounded-lg text-xs font-extrabold ${cg.registeredCount >= rules.maxPerCaregiver ? 'bg-amber-100 text-amber-800' : (cg.registeredCount > 0 ? 'bg-emerald-100 text-emerald-800' : 'bg-slate-100 text-slate-600')}">
                          ${cg.registeredCount} / ${rules.maxPerCaregiver} ca
                        </span>
                      </div>
                    </td>

                    <td class="px-6 py-4">
                      <c:choose>
                        <c:when test="${empty cg.registrations}">
                          <span class="text-xs text-slate-400 italic">Chưa đăng ký ca nào</span>
                        </c:when>
                        <c:otherwise>
                          <div class="flex flex-wrap gap-1.5">
                            <c:forEach var="reg" items="${cg.registrations}">
                              <span class="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-lg bg-brand-50 text-brand-800 border border-brand-200 text-xs font-semibold">
                                ${reg.shiftSlotLabel} (${reg.startTime}–${reg.endTime})
                                <form action="${pageContext.request.contextPath}/manager/shifts" method="POST" class="inline"
                                      onsubmit="return confirm('Hủy ca đăng ký này của Caregiver?');">
                                  <input type="hidden" name="action" value="cancel_registration" />
                                  <input type="hidden" name="date" value="${selectedDate}" />
                                  <input type="hidden" name="registrationId" value="${reg.registrationId}" />
                                  <button type="submit" class="text-rose-500 hover:text-rose-700 font-bold" title="Hủy ca này">&times;</button>
                                </form>
                              </span>
                            </c:forEach>
                          </div>
                        </c:otherwise>
                      </c:choose>
                    </td>

                    <td class="px-6 py-4">
                      <span class="px-2.5 py-1 rounded-lg bg-indigo-50 text-indigo-700 text-xs font-bold">
                        ${cg.bookingCount} booking
                      </span>
                    </td>

                    <td class="px-6 py-4">
                      <c:choose>
                        <c:when test="${cg.available}">
                          <span class="inline-flex items-center gap-1 px-2.5 py-1 rounded-full bg-emerald-50 text-emerald-700 text-xs font-bold">
                            <span class="w-1.5 h-1.5 rounded-full bg-emerald-500"></span> Sẵn sàng
                          </span>
                        </c:when>
                        <c:otherwise>
                          <span class="inline-flex items-center gap-1 px-2.5 py-1 rounded-full bg-slate-100 text-slate-600 text-xs font-bold">
                            <span class="w-1.5 h-1.5 rounded-full bg-slate-400"></span> Tạm nghỉ
                          </span>
                        </c:otherwise>
                      </c:choose>
                    </td>

                    <td class="px-6 py-4 text-right">
                      <form action="${pageContext.request.contextPath}/manager/shifts" method="POST" class="inline">
                        <input type="hidden" name="action" value="toggle_available" />
                        <input type="hidden" name="date" value="${selectedDate}" />
                        <input type="hidden" name="caregiverId" value="${cg.caregiverId}" />
                        <button type="submit"
                                class="px-3 py-1.5 rounded-xl border border-slate-300 hover:bg-slate-100 text-xs font-semibold text-slate-700 transition">
                          ${cg.available ? 'Tạm ngưng' : 'Mở nhận ca'}
                        </button>
                      </form>
                    </td>
                  </tr>
                </c:forEach>
              </tbody>
            </table>
          </div>
        </c:otherwise>
      </c:choose>
    </div>
  </main>

  <%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
