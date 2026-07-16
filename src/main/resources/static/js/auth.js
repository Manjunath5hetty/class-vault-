// Authentication JavaScript
class AuthManager {
    constructor() {
        this.init();
    }

    init() {
        this.setupPasswordValidation();
        this.setupRoleBasedFields();
        this.setupFormValidation();
        this.setupAutoLogout();
    }

    setupPasswordValidation() {
        const password = document.getElementById('password');
        const confirmPassword = document.getElementById('confirmPassword');

        if (password && confirmPassword) {
            const validatePassword = () => {
                if (password.value !== confirmPassword.value) {
                    confirmPassword.setCustomValidity("Passwords don't match");
                    confirmPassword.classList.add('is-invalid');
                } else {
                    confirmPassword.setCustomValidity('');
                    confirmPassword.classList.remove('is-invalid');
                }
            };

            password.addEventListener('change', validatePassword);
            confirmPassword.addEventListener('keyup', validatePassword);
        }
    }

    setupRoleBasedFields() {
        const roleSelect = document.getElementById('role');
        if (roleSelect) {
            const toggleFields = () => {
                const role = roleSelect.value;
                const classNameField = document.getElementById('className');
                const departmentField = document.getElementById('department');
                const nameField = document.getElementById('name');

                // Reset all fields
                if (classNameField) classNameField.required = false;
                if (departmentField) departmentField.required = false;
                if (nameField) nameField.required = true;

                // Set requirements based on role
                switch (role) {
                    case 'STUDENT':
                        if (classNameField) classNameField.required = true;
                        if (departmentField) departmentField.required = true;
                        break;
                    case 'FACULTY':
                        if (departmentField) departmentField.required = true;
                        break;
                    case 'HOD':
                        if (departmentField) departmentField.required = true;
                        break;
                    case 'ADMIN':
                        // No additional requirements
                        break;
                }
            };

            roleSelect.addEventListener('change', toggleFields);
            toggleFields(); // Initial call
        }
    }

    setupFormValidation() {
        const forms = document.querySelectorAll('form');
        forms.forEach(form => {
            form.addEventListener('submit', (e) => {
                if (!this.validateForm(form)) {
                    e.preventDefault();
                    this.showFormErrors(form);
                }
            });
        });
    }

    validateForm(form) {
        let isValid = true;
        const inputs = form.querySelectorAll('input, select, textarea');

        inputs.forEach(input => {
            if (!input.checkValidity()) {
                isValid = false;
                input.classList.add('is-invalid');
            } else {
                input.classList.remove('is-invalid');
            }
        });

        return isValid;
    }

    showFormErrors(form) {
        const firstInvalid = form.querySelector('.is-invalid');
        if (firstInvalid) {
            firstInvalid.focus();
        }

        // Show error message
        window.ClassVault?.showNotification('Please fix the errors in the form before submitting.', 'error');
    }

    setupAutoLogout() {
        // Auto logout after 30 minutes of inactivity
        let timeout;
        const resetTimer = () => {
            clearTimeout(timeout);
            timeout = setTimeout(() => {
                if (confirm('Your session is about to expire. Would you like to stay logged in?')) {
                    resetTimer();
                } else {
                    window.location.href = '/logout';
                }
            }, 30 * 60 * 1000); // 30 minutes
        };

        // Reset timer on user activity
        ['mousedown', 'mousemove', 'keypress', 'scroll', 'touchstart'].forEach(event => {
            document.addEventListener(event, resetTimer, false);
        });

        resetTimer();
    }

    // Login specific functionality
    setupLoginForm() {
        const loginForm = document.getElementById('loginForm');
        if (loginForm) {
            loginForm.addEventListener('submit', (e) => {
                const submitBtn = loginForm.querySelector('button[type="submit"]');
                if (submitBtn) {
                    submitBtn.disabled = true;
                    submitBtn.innerHTML = '<span class="loading-spinner"></span> Signing in...';
                }
            });
        }
    }

    // Registration specific functionality
    setupRegistrationForm() {
        const registerForm = document.getElementById('registerForm');
        if (registerForm) {
            // Real-time email validation
            const emailInput = document.getElementById('email');
            if (emailInput) {
                emailInput.addEventListener('blur', () => {
                    if (emailInput.value && !window.ClassVault?.isValidEmail(emailInput.value)) {
                        emailInput.classList.add('is-invalid');
                        const errorDiv = emailInput.parentNode.querySelector('.invalid-feedback') || document.createElement('div');
                        errorDiv.className = 'invalid-feedback';
                        errorDiv.textContent = 'Please enter a valid email address.';
                        emailInput.parentNode.appendChild(errorDiv);
                    }
                });
            }

            // Username availability check
            const usernameInput = document.getElementById('username');
            if (usernameInput) {
                const checkUsername = window.ClassVault?.debounce(async () => {
                    if (usernameInput.value.length >= 3) {
                        // Simulate username check
                        const isAvailable = await this.checkUsernameAvailability(usernameInput.value);
                        if (!isAvailable) {
                            usernameInput.classList.add('is-invalid');
                            const errorDiv = usernameInput.parentNode.querySelector('.invalid-feedback') || document.createElement('div');
                            errorDiv.className = 'invalid-feedback';
                            errorDiv.textContent = 'Username is already taken.';
                            usernameInput.parentNode.appendChild(errorDiv);
                        } else {
                            usernameInput.classList.remove('is-invalid');
                            const errorDiv = usernameInput.parentNode.querySelector('.invalid-feedback');
                            if (errorDiv) errorDiv.remove();
                        }
                    }
                }, 500);

                usernameInput.addEventListener('input', checkUsername);
            }
        }
    }

    async checkUsernameAvailability(username) {
        // Simulate API call
        return new Promise((resolve) => {
            setTimeout(() => {
                // In real implementation, this would be an API call
                const takenUsernames = ['admin', 'faculty1', 'student1', 'hod_cse'];
                resolve(!takenUsernames.includes(username));
            }, 300);
        });
    }
}

// Initialize auth manager
document.addEventListener('DOMContentLoaded', function() {
    window.AuthManager = new AuthManager();
});