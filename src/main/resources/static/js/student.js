// Student Dashboard JavaScript
class StudentDashboard {
    constructor() {
        this.init();
    }

    init() {
        this.setupResumeUpload();
        this.setupProfileForm();
        this.setupDataCharts();
        this.setupEventListeners();
    }

    setupResumeUpload() {
        const resumeInput = document.getElementById('resume');
        if (resumeInput) {
            resumeInput.addEventListener('change', (e) => {
                this.validateResumeFile(e.target.files[0]);
            });

            // Drag and drop support
            const uploadArea = document.querySelector('.file-upload-area');
            if (uploadArea) {
                this.setupDragAndDrop(uploadArea, resumeInput);
            }
        }
    }

    validateResumeFile(file) {
        if (!file) return;

        const allowedTypes = [
            'application/pdf',
            'application/msword',
            'application/vnd.openxmlformats-officedocument.wordprocessingml.document'
        ];

        const maxSize = 10 * 1024 * 1024; // 10MB

        if (!allowedTypes.includes(file.type)) {
            this.showFileError('Please select a PDF or Word document only.');
            return false;
        }

        if (file.size > maxSize) {
            this.showFileError('File size must be less than 10MB.');
            return false;
        }

        this.showFileSuccess('File is valid and ready for upload.');
        return true;
    }

    setupDragAndDrop(uploadArea, fileInput) {
        ['dragenter', 'dragover', 'dragleave', 'drop'].forEach(eventName => {
            uploadArea.addEventListener(eventName, this.preventDefaults, false);
        });

        ['dragenter', 'dragover'].forEach(eventName => {
            uploadArea.addEventListener(eventName, () => this.highlight(uploadArea), false);
        });

        ['dragleave', 'drop'].forEach(eventName => {
            uploadArea.addEventListener(eventName, () => this.unhighlight(uploadArea), false);
        });

        uploadArea.addEventListener('drop', (e) => {
            const dt = e.dataTransfer;
            const files = dt.files;
            fileInput.files = files;

            const event = new Event('change', { bubbles: true });
            fileInput.dispatchEvent(event);
        });

        uploadArea.addEventListener('click', () => {
            fileInput.click();
        });
    }

    preventDefaults(e) {
        e.preventDefault();
        e.stopPropagation();
    }

    highlight(element) {
        element.classList.add('dragover');
    }

    unhighlight(element) {
        element.classList.remove('dragover');
    }

    setupProfileForm() {
        const profileForm = document.querySelector('form[th\\:action*="/profile/update"]');
        if (profileForm) {
            profileForm.addEventListener('submit', (e) => {
                if (!this.validateProfileForm(profileForm)) {
                    e.preventDefault();
                }
            });

            // Real-time validation
            this.setupRealTimeValidation(profileForm);
        }
    }

    validateProfileForm(form) {
        let isValid = true;
        const email = form.querySelector('#email');
        const contact = form.querySelector('#contact');

        if (email && email.value && !window.ClassVault?.isValidEmail(email.value)) {
            this.showFieldError(email, 'Please enter a valid email address.');
            isValid = false;
        }

        if (contact && contact.value && !window.ClassVault?.isValidPhone(contact.value)) {
            this.showFieldError(contact, 'Please enter a valid contact number.');
            isValid = false;
        }

        return isValid;
    }

    setupRealTimeValidation(form) {
        const inputs = form.querySelectorAll('input, select');
        inputs.forEach(input => {
            input.addEventListener('input', () => {
                this.clearFieldError(input);
            });

            input.addEventListener('blur', () => {
                this.validateField(input);
            });
        });
    }

    validateField(field) {
        switch (field.type) {
            case 'email':
                if (field.value && !window.ClassVault?.isValidEmail(field.value)) {
                    this.showFieldError(field, 'Please enter a valid email address.');
                    return false;
                }
                break;
            case 'tel':
                if (field.value && !window.ClassVault?.isValidPhone(field.value)) {
                    this.showFieldError(field, 'Please enter a valid contact number.');
                    return false;
                }
                break;
        }
        return true;
    }

    showFieldError(field, message) {
        field.classList.add('is-invalid');
        let errorDiv = field.parentNode.querySelector('.invalid-feedback');
        if (!errorDiv) {
            errorDiv = document.createElement('div');
            errorDiv.className = 'invalid-feedback';
            field.parentNode.appendChild(errorDiv);
        }
        errorDiv.textContent = message;
    }

    clearFieldError(field) {
        field.classList.remove('is-invalid');
        const errorDiv = field.parentNode.querySelector('.invalid-feedback');
        if (errorDiv) {
            errorDiv.remove();
        }
    }

    setupDataCharts() {
        // Initialize marks chart if needed
        const marksTable = document.querySelector('.table');
        if (marksTable) {
            this.initializeMarksChart();
        }

        // Initialize attendance chart
        const attendanceTable = document.querySelector('#attendanceTable');
        if (attendanceTable) {
            this.initializeAttendanceChart();
        }
    }

    initializeMarksChart() {
        // This would integrate with a charting library like Chart.js
        console.log('Initializing marks chart...');

        // Example Chart.js integration:
        /*
        const ctx = document.getElementById('marksChart').getContext('2d');
        const marksChart = new Chart(ctx, {
            type: 'bar',
            data: {
                labels: ['Subject 1', 'Subject 2', 'Subject 3'],
                datasets: [{
                    label: 'Marks',
                    data: [85, 92, 78],
                    backgroundColor: 'rgba(52, 152, 219, 0.8)'
                }]
            },
            options: {
                responsive: true,
                scales: {
                    y: {
                        beginAtZero: true,
                        max: 100
                    }
                }
            }
        });
        */
    }

    initializeAttendanceChart() {
        console.log('Initializing attendance chart...');

        // Similar to marks chart, this would create a chart for attendance
    }

    setupEventListeners() {
        // Download resume
        const downloadBtn = document.querySelector('[data-download-resume]');
        if (downloadBtn) {
            downloadBtn.addEventListener('click', () => {
                this.downloadResume();
            });
        }

        // View resume
        const viewBtn = document.querySelector('[data-view-resume]');
        if (viewBtn) {
            viewBtn.addEventListener('click', () => {
                this.viewResume();
            });
        }

        // Calculate age from DOB
        const dobInput = document.getElementById('dob');
        if (dobInput) {
            dobInput.addEventListener('change', () => {
                this.calculateAge(dobInput.value);
            });
        }
    }

    calculateAge(dob) {
        if (!dob) return;

        const birthDate = new Date(dob);
        const today = new Date();
        let age = today.getFullYear() - birthDate.getFullYear();
        const monthDiff = today.getMonth() - birthDate.getMonth();

        if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birthDate.getDate())) {
            age--;
        }

        console.log('Calculated age:', age);
        // You could display this somewhere in the UI
    }

    async downloadResume() {
        try {
            window.ClassVault?.showNotification('Downloading resume...', 'info');
            // The actual download would be handled by the backend
        } catch (error) {
            window.ClassVault?.showNotification('Failed to download resume', 'error');
        }
    }

    async viewResume() {
        try {
            // Open resume in new tab or embedded viewer
            window.open('/student/resume/view', '_blank');
        } catch (error) {
            window.ClassVault?.showNotification('Failed to view resume', 'error');
        }
    }

    showFileError(message) {
        window.ClassVault?.showNotification(message, 'error');
    }

    showFileSuccess(message) {
        window.ClassVault?.showNotification(message, 'success');
    }

    // Performance analytics
    trackPageView() {
        // Track student dashboard views
        const data = {
            page: 'student_dashboard',
            timestamp: new Date().toISOString(),
            userType: 'student'
        };
        console.log('Page view tracked:', data);
    }
}

// Initialize student dashboard
document.addEventListener('DOMContentLoaded', function() {
    window.StudentDashboard = new StudentDashboard();

    // Track page view
    if (window.StudentDashboard) {
        window.StudentDashboard.trackPageView();
    }
});