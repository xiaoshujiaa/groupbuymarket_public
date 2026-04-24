document.addEventListener("DOMContentLoaded", () => {
  const loginForm = document.getElementById("loginForm");
  const errorMessage = document.getElementById("errorMessage");
  const submitBtn = document.getElementById("submitBtn");
  const btnText = submitBtn.querySelector(".btn-text");

  // 表单提交事件
  loginForm.addEventListener("submit", (e) => {
    e.preventDefault();

    const username = document.getElementById("username").value.trim();
    const password = document.getElementById("password").value;

    // 表单校验
    if (!username) {
      showError("用户名不能为空");
      return;
    }

    if (!password) {
      showError("密码不能为空");
      return;
    }

    // 隐藏错误信息
    hideError();

    // 登录中状态
    submitBtn.disabled = true;
    btnText.textContent = "登录中...";
    submitBtn.style.opacity = "0.8";

    // 设置 Cookie（有效期 1 天）
    const expirationDate = new Date();
    expirationDate.setDate(expirationDate.getDate() + 1);
    document.cookie = `username=${encodeURIComponent(username)}; expires=${expirationDate.toUTCString()}; path=/`;

    // 模拟网络延迟，平滑跳转
    setTimeout(() => {
      window.location.href = "index.html";
    }, 600);
  });

  // 显示错误信息
  function showError(message) {
    errorMessage.textContent = message;
    errorMessage.style.display = "block";
  }

  // 隐藏错误信息
  function hideError() {
    errorMessage.style.display = "none";
  }

  // 输入框聚焦时隐藏错误
  const inputs = document.querySelectorAll(".form-input");
  inputs.forEach(input => {
    input.addEventListener("focus", hideError);
  });
});
