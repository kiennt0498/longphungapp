import { useState, useRef, useEffect, useCallback } from "react";
import { toast } from "react-toastify";

export const useNhanViec = (stompClient, maNV, options = {}) => {
  const [loadingNhanId, setLoadingNhanId] = useState(null);
  const [loadingNopId, setLoadingNopId] = useState(null);

  const pendingRequestRef = useRef({
    type: null, // "NHAN" | "NOP"
    id: null,
    timeoutTimer: null,
    onSuccess: null,
    onError: null,
  });

  const clearPending = useCallback(() => {
    if (pendingRequestRef.current.timeoutTimer) {
      clearTimeout(pendingRequestRef.current.timeoutTimer);
    }
    pendingRequestRef.current = {
      type: null,
      id: null,
      timeoutTimer: null,
      onSuccess: null,
      onError: null,
    };
    setLoadingNhanId(null);
    setLoadingNopId(null);
  }, []);

  useEffect(() => {
    return () => {
      if (pendingRequestRef.current.timeoutTimer) {
        clearTimeout(pendingRequestRef.current.timeoutTimer);
      }
    };
  }, []);

  // Xử lý khi nhận được data mới từ topic /topic/jobsNhan/{maNV}
  const handleJobsNhanUpdate = useCallback((data) => {
    const pending = pendingRequestRef.current;
    if (!pending.type || !pending.id) return;

    const targetId = Number(pending.id);

    if (pending.type === "NHAN") {
      // Khi nhận việc thành công, công việc sẽ có trong danh sách đang làm
      const isAccepted = Array.isArray(data) && data.some((j) => Number(j.id || j) === targetId);
      if (isAccepted) {
        const onSuccess = pending.onSuccess;
        clearPending();
        toast.success("Bạn đã nhận việc thành công!");
        onSuccess?.();
      }
    } else if (pending.type === "NOP") {
      // Khi nộp việc/hoàn thành thành công, công việc sẽ không còn trong danh sách đang làm
      const isStillInList = Array.isArray(data) && data.some((j) => Number(j.id || j) === targetId);
      if (!isStillInList) {
        const onSuccess = pending.onSuccess;
        clearPending();
        toast.success("Bạn đã hoàn thành công việc thành công!");
        onSuccess?.();
      }
    }
  }, [clearPending]);

  // Xử lý khi nhận được data mới từ topic /topic/jobshoanthanhtk/{maNV}
  const handleJobsHoanThanhUpdate = useCallback((data) => {
    const pending = pendingRequestRef.current;
    if (pending.type === "NOP" && pending.id) {
      const targetId = Number(pending.id);
      const isCompleted = Array.isArray(data) && data.some((j) => Number(j.id || j) === targetId);
      if (isCompleted) {
        const onSuccess = pending.onSuccess;
        clearPending();
        toast.success("Bạn đã hoàn thành công việc thành công!");
        onSuccess?.();
      }
    }
  }, [clearPending]);

  // Xử lý khi nhận được lỗi từ socket hoặc server
  const handleServerError = useCallback((errorMsg) => {
    const pending = pendingRequestRef.current;
    if (pending.type && pending.id) {
      const onError = pending.onError;
      clearPending();
      toast.error(errorMsg || "Đã xảy ra lỗi khi gửi dữ liệu lên máy chủ!");
      onError?.(new Error(errorMsg));
    }
  }, [clearPending]);

  const handleNhanViec = (data, onSuccess, onError) => {
    const rawId = (data && typeof data === "object") ? data.id : data;
    if (!rawId) return;
    const id = Number(rawId);

    if (loadingNhanId || loadingNopId) {
      toast.warning("Hệ thống đang xử lý, vui lòng đợi trong giây lát!");
      return;
    }

    if (!stompClient.current || !stompClient.current.connected) {
      toast.error("Chưa kết nối đến máy chủ. Vui lòng kiểm tra lại kết nối!");
      return;
    }

    setLoadingNhanId(id);

    const timeoutTimer = setTimeout(() => {
      if (pendingRequestRef.current.id === id) {
        const errCb = pendingRequestRef.current.onError;
        clearPending();
        toast.error("Quá thời gian phản hồi từ máy chủ!");
        errCb?.(new Error("Timeout"));
      }
    }, 10000);

    pendingRequestRef.current = {
      type: "NHAN",
      id,
      timeoutTimer,
      onSuccess: typeof onSuccess === "function" ? onSuccess : null,
      onError: typeof onError === "function" ? onError : null,
    };

    try {
      stompClient.current.publish({
        destination: "/app/nhan",
        body: JSON.stringify({ id, maNV }),
      });
    } catch (err) {
      clearPending();
      toast.error("Không thể gửi dữ liệu nhận việc lên máy chủ!");
      onError?.(err);
    }
  };

  const handleNopViec = (data, onSuccessOrFileUp, ...extra) => {
    const rawId = (data && typeof data === "object") ? data.id : data;
    if (!rawId) return;
    const id = Number(rawId);

    const onSuccess = typeof onSuccessOrFileUp === "function"
      ? onSuccessOrFileUp
      : (typeof extra[0] === "function" ? extra[0] : null);
    const onError = typeof extra[extra.length - 1] === "function" && extra.length > 1
      ? extra[extra.length - 1]
      : null;

    if (loadingNhanId || loadingNopId) {
      toast.warning("Hệ thống đang xử lý, vui lòng đợi trong giây lát!");
      return;
    }

    if (!stompClient.current || !stompClient.current.connected) {
      toast.error("Chưa kết nối đến máy chủ. Vui lòng kiểm tra lại kết nối!");
      return;
    }

    setLoadingNopId(id);

    const timeoutTimer = setTimeout(() => {
      if (pendingRequestRef.current.id === id) {
        const errCb = pendingRequestRef.current.onError;
        clearPending();
        toast.error("Quá thời gian phản hồi từ máy chủ!");
        errCb?.(new Error("Timeout"));
      }
    }, 10000);

    pendingRequestRef.current = {
      type: "NOP",
      id,
      timeoutTimer,
      onSuccess,
      onError,
    };

    try {
      stompClient.current.publish({
        destination: "/app/nopcv",
        body: JSON.stringify({ id, maNV }),
      });
    } catch (err) {
      clearPending();
      toast.error("Không thể gửi dữ liệu hoàn thành lên máy chủ!");
      onError?.(err);
    }
  };

  const handHoanDon = (values) => {
    if (!stompClient.current || !stompClient.current.connected) {
      toast.error("Chưa kết nối đến máy chủ. Vui lòng thử lại!");
      return;
    }
    stompClient.current.publish({
      destination: "/app/hoandon",
      body: JSON.stringify({
        id: values.id,
        maNV: values?.nhanVien?.id,
        soLuongHoan: 0,
      }),
    });
    toast.success("Bạn đã gửi yêu cầu hoàn đơn!");
  };

  return {
    handleNhanViec,
    handleNopViec,
    handHoanDon,
    loadingNhanId,
    loadingNopId,
    loading: Boolean(loadingNhanId || loadingNopId),
    handleJobsNhanUpdate,
    handleJobsHoanThanhUpdate,
    handleServerError,
  };
};