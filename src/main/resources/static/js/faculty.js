// Faculty Dashboard JavaScript
class FacultyDashboard {
    constructor() {
        this.init();
    }

    init() {
        this.setupStudentSearch();
        this.setupMarksManagement();
        this.setupAttendanceManagement();
        this.setupActivityManagement();
        this.setupBulkOperations();
    }

    setupStudentSearch() {
        const searchInput = document.getElementById('studentSearch');
        if (searchInput) {
            const searchHandler = window.ClassVault?.debounce(() => {
                this.filterStudents(searchInput.value);
            }, 300);

            searchInput.addEventListener('input', searchHandler);
        }
    }

    filterStudents(searchTerm) {
        const studentRows = document.querySelectorAll('.student-row');
        const searchLower = searchTerm.toLowerCase();

        studentRows.forEach(row => {
            const studentName = row.querySelector('.student-name')?.textContent.toLowerCase() || '';
            const studentId = row.querySelector('.student-id')?.textContent.toLowerCase() || '';

            if (studentName.includes(searchLower) || studentId.includes(searchLower)) {
                row.style.display = '';
            } else {
                row.style.display = 'none';
            }
        });
    }

    setupMarksManagement() {
        const marksForm = document.querySelector('form[action*="/marks/save"]');
        if (marksForm) {
            marksForm.addEventListener('submit', (e) => {
                if (!this.validateMarksForm(marksForm)) {
                    e.preventDefault();
                }
            });

            // Real-time marks validation
            this.setupMarksValidation();
        }
    }

    validateMarksForm(form) {
        let isValid = true;
        const marksInputs = form.querySelectorAll('input[name="marks"]');

        marksInputs.forEach(input => {
            const marks = parseInt(input.value);
            if (input.value && (marks < 0 || marks > 100)) {
                this.showFieldError(input, 'Marks must be between 0 and 100.');
                isValid = false;
            } else {
                this.clearFieldError(input);
            }
        });

        return isValid;
    }

    setupMarksValidation() {
        const marksInputs = document.querySelectorAll('input[name="marks"]');
        marksInputs.forEach(input => {
            input.addEventListener('input', (e) => {
                const value = e.target.value;
                if (value && (value < 0 || value > 100)) {
                    e.target.classList.add('is-invalid');
                } else {
                    e.target.classList.remove('is-invalid');
                }
            });
        });
    }

    setupAttendanceManagement() {
        const attendanceForm = document.querySelector('form[action*="/attendance/save"]');
        if (attendanceForm) {
            attendanceForm.addEventListener('submit', (e) => {
                if (!this.validateAttendanceForm(attendanceForm)) {
                    e.preventDefault();
                }
            });

            // Real-time attendance validation
            this.setupAttendanceValidation();
        }
    }

    validateAttendanceForm(form) {
        let isValid = true;
        const percentageInputs = form.querySelectorAll('input[name="percentage"]');

        percentageInputs.forEach(input => {
            const percentage = parseFloat(input.value);
            if (input.value && (percentage < 0 || percentage > 100)) {
                this.showFieldError(input, 'Attendance percentage must be between 0 and 100.');
                isValid = false;
            } else {
                this.clearFieldError(input);
            }
        });

        return isValid;
    }

    setupAttendanceValidation() {
        const percentageInputs = document.querySelectorAll('input[name="percentage"]');
        percentageInputs.forEach(input => {
            input.addEventListener('input', (e) => {
                const value = e.target.value;
                if (value && (value < 0 || value > 100)) {
                    e.target.classList.add('is-invalid');
                } else {
                    e.target.classList.remove('is-invalid');
                }
            });
        });
    }

    setupActivityManagement() {
        const activityModal = document.getElementById('addActivityModal');
        if (activityModal) {
            // Set up modal show event
            activityModal.addEventListener('show.bs.modal', (e) => {
                const button = e.relatedTarget;
                const studentId = button.getAttribute('data-student-id');
                const studentName = button.getAttribute('data-student-name');

                const modalStudentId = activityModal.querySelector('#modalStudentId');
                const modalStudentName = activityModal.querySelector('#modalStudentName');

                if (modalStudentId && modalStudentName) {
                    modalStudentId.value = studentId;
                    modalStudentName.value = studentName;
                }
            });

            // File validation for certificates
            const certificateInput = activityModal.querySelector('input[type="file"]');
            if (certificateInput) {
                certificateInput.addEventListener('change', (e) => {
                    this.validateCertificateFile(e.target.files[0]);
                });
            }
        }
    }

    validateCertificateFile(file) {
        if (!file) return;

        const allowedTypes = [
            'image/jpeg',
            'image/png',
            'image/jpg',
            'application/pdf'
        ];

        const maxSize = 10 * 1024 * 1024; // 10MB

        if (!allowedTypes.includes(file.type)) {
            this.showFileError('Please select only JPEG, PNG, or PDF files.');
            return false;
        }

        if (file.size > maxSize) {
            this.showFileError('File size must be less than 10MB.');
            return false;
        }

        return true;
    }

    setupBulkOperations() {
        const selectAllCheckbox = document.getElementById('selectAll');
        if (selectAllCheckbox) {
            selectAllCheckbox.addEventListener('change', (e) => {
                this.toggleAllStudents(e.target.checked);
            });
        }

        // Bulk marks entry
        const bulkMarksBtn = document.querySelector('[data-bulk-marks]');
        if (bulkMarksBtn) {
            bulkMarksBtn.addEventListener('click', () => {
                this.openBulkMarksModal();
            });
        }

        // Bulk attendance entry
        const bulkAttendanceBtn = document.querySelector('[data-bulk-attendance]');
        if (bulkAttendanceBtn) {
            bulkAttendanceBtn.addEventListener('click', () => {
                this.openBulkAttendanceModal();
            });
        }
    }

    toggleAllStudents(checked) {
        const studentCheckboxes = document.querySelectorAll('.student-checkbox');
        studentCheckboxes.forEach(checkbox => {
            checkbox.checked = checked;
        });
    }

    openBulkMarksModal() {
        // Implementation for bulk marks modal
        window.ClassVault?.showNotification('Bulk marks feature would open here', 'info');
    }

    openBulkAttendanceModal() {
        // Implementation for bulk attendance modal
        window.ClassVault?.showNotification('Bulk attendance feature would open here', 'info');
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

    showFileError(message) {
        window.ClassVault?.showNotification(message, 'error');
    }

    // Analytics and reporting
    generateClassReport() {
        const reportData = {
            totalStudents: document.querySelectorAll('.student-row').length,
            averageMarks: this.calculateAverageMarks(),
            averageAttendance: this.calculateAverageAttendance(),
            generatedAt: new Date().toISOString()
        };

        console.log('Class Report:', reportData);
        return reportData;
    }

    calculateAverageMarks() {
        // Implementation to calculate average marks
        return 75.5; // Example value
    }

    calculateAverageAttendance() {
        // Implementation to calculate average attendance
        return 85.2; // Example value
    }
}

// Initialize faculty dashboard
document.addEventListener('DOMContentLoaded', function() {
    window.FacultyDashboard = new FacultyDashboard();
});
