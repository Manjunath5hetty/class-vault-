// HOD Dashboard JavaScript
class HODDashboard {
    constructor() {
        this.init();
    }

    init() {
        this.setupStudentSearch();
        this.setupDepartmentReports();
        this.setupDataVisualization();
        this.setupExportFunctionality();
        this.setupEventListeners();
    }

    setupStudentSearch() {
        const searchInput = document.getElementById('studentSearch');
        if (searchInput) {
            const searchHandler = window.ClassVault?.debounce(() => {
                this.filterStudents(searchInput.value);
            }, 300);

            searchInput.addEventListener('input', searchHandler);
        }

        // Department filter
        const deptFilter = document.getElementById('departmentFilter');
        if (deptFilter) {
            deptFilter.addEventListener('change', () => {
                this.applyFilters();
            });
        }
    }

    filterStudents(searchTerm) {
        const studentRows = document.querySelectorAll('.student-row');
        const searchLower = searchTerm.toLowerCase();

        studentRows.forEach(row => {
            const studentName = row.querySelector('.student-name')?.textContent.toLowerCase() || '';
            const studentId = row.querySelector('.student-id')?.textContent.toLowerCase() || '';
            const studentDept = row.querySelector('.student-dept')?.textContent.toLowerCase() || '';

            if (studentName.includes(searchLower) ||
                studentId.includes(searchLower) ||
                studentDept.includes(searchLower)) {
                row.style.display = '';
            } else {
                row.style.display = 'none';
            }
        });
    }

    applyFilters() {
        const searchTerm = document.getElementById('studentSearch')?.value.toLowerCase() || '';
        const deptFilter = document.getElementById('departmentFilter')?.value || '';

        const studentRows = document.querySelectorAll('.student-row');

        studentRows.forEach(row => {
            const studentName = row.querySelector('.student-name')?.textContent.toLowerCase() || '';
            const studentDept = row.querySelector('.student-dept')?.textContent || '';

            const matchesSearch = !searchTerm || studentName.includes(searchTerm);
            const matchesDept = !deptFilter || studentDept === deptFilter;

            if (matchesSearch && matchesDept) {
                row.style.display = '';
            } else {
                row.style.display = 'none';
            }
        });
    }

    setupDepartmentReports() {
        // Initialize department statistics
        this.calculateDepartmentStats();

        // Setup report generation
        const reportButtons = document.querySelectorAll('[data-report-type]');
        reportButtons.forEach(button => {
            button.addEventListener('click', () => {
                const reportType = button.getAttribute('data-report-type');
                this.generateDepartmentReport(reportType);
            });
        });
    }

    calculateDepartmentStats() {
        const students = document.querySelectorAll('.student-row');
        const stats = {
            totalStudents: students.length,
            withResume: 0,
            averageAttendance: 0,
            departmentPerformance: {}
        };

        students.forEach(student => {
            // Count students with resumes
            const resumeBadge = student.querySelector('.resume-status');
            if (resumeBadge && resumeBadge.textContent.includes('Uploaded')) {
                stats.withResume++;
            }

            // Calculate average attendance (simulated)
            const attendanceCell = student.querySelector('.attendance-percentage');
            if (attendanceCell) {
                const attendance = parseFloat(attendanceCell.textContent) || 0;
                stats.averageAttendance += attendance;
            }
        });

        stats.averageAttendance = students.length > 0 ? stats.averageAttendance / students.length : 0;

        // Update UI with stats
        this.updateStatsDisplay(stats);
        return stats;
    }

    updateStatsDisplay(stats) {
        // Update resume completion rate
        const resumeRate = document.getElementById('resumeCompletionRate');
        if (resumeRate) {
            const rate = stats.totalStudents > 0 ? (stats.withResume / stats.totalStudents * 100) : 0;
            resumeRate.textContent = `${rate.toFixed(1)}%`;
        }

        // Update average attendance
        const avgAttendance = document.getElementById('averageAttendance');
        if (avgAttendance) {
            avgAttendance.textContent = `${stats.averageAttendance.toFixed(1)}%`;
        }
    }

    setupDataVisualization() {
        // Initialize charts for department data
        this.initializeDepartmentCharts();

        // Setup performance metrics
        this.setupPerformanceMetrics();
    }

    initializeDepartmentCharts() {
        // This would integrate with Chart.js for visualizations
        console.log('Initializing department charts...');

        // Example: Student distribution by year
        this.createYearDistributionChart();

        // Example: Performance trends
        this.createPerformanceTrendChart();
    }

    createYearDistributionChart() {
        // Implementation for year distribution chart
        const yearData = this.calculateYearDistribution();
        console.log('Year distribution:', yearData);

        /* Chart.js example:
        const ctx = document.getElementById('yearDistributionChart').getContext('2d');
        new Chart(ctx, {
            type: 'bar',
            data: {
                labels: Object.keys(yearData),
                datasets: [{
                    label: 'Students',
                    data: Object.values(yearData),
                    backgroundColor: 'rgba(52, 152, 219, 0.8)'
                }]
            }
        });
        */
    }

    createPerformanceTrendChart() {
        // Implementation for performance trend chart
        console.log('Creating performance trend chart...');
    }

    calculateYearDistribution() {
        const students = document.querySelectorAll('.student-row');
        const distribution = {};

        students.forEach(student => {
            const year = student.querySelector('.student-year')?.textContent || 'Unknown';
            distribution[year] = (distribution[year] || 0) + 1;
        });

        return distribution;
    }

    setupPerformanceMetrics() {
        // Calculate and display various performance metrics
        const metrics = this.calculatePerformanceMetrics();
        this.displayPerformanceMetrics(metrics);
    }

    calculatePerformanceMetrics() {
        return {
            departmentAverage: 78.5,
            topPerformer: 'John Doe - 95%',
            improvementRate: '+5.2%',
            attendanceRate: '87.3%'
        };
    }

    displayPerformanceMetrics(metrics) {
        // Update metric cards in the UI
        Object.keys(metrics).forEach(metric => {
            const element = document.getElementById(`${metric}Metric`);
            if (element) {
                element.textContent = metrics[metric];
            }
        });
    }

    setupExportFunctionality() {
        const exportButtons = document.querySelectorAll('[data-export]');
        exportButtons.forEach(button => {
            button.addEventListener('click', () => {
                const format = button.getAttribute('data-export');
                this.exportDepartmentData(format);
            });
        });

        // Print functionality
        const printBtn = document.querySelector('[data-print-report]');
        if (printBtn) {
            printBtn.addEventListener('click', () => {
                this.printDepartmentReport();
            });
        }
    }

    exportDepartmentData(format) {
        const department = document.querySelector('.department-name')?.textContent || 'Department';
        const data = this.prepareExportData();

        window.ClassVault?.showNotification(`Exporting ${department} data as ${format.toUpperCase()}...`, 'info');

        // Simulate export process
        setTimeout(() => {
            window.ClassVault?.showNotification(`${department} data exported successfully as ${format.toUpperCase()}`, 'success');

            // In real implementation, this would trigger download
            this.downloadExportFile(data, format, department);
        }, 1500);
    }

    prepareExportData() {
        const students = [];
        const studentRows = document.querySelectorAll('.student-row:not([style*="display: none"])');

        studentRows.forEach(row => {
            students.push({
                id: row.querySelector('.student-id')?.textContent || '',
                name: row.querySelector('.student-name')?.textContent || '',
                year: row.querySelector('.student-year')?.textContent || '',
                attendance: row.querySelector('.attendance-percentage')?.textContent || '',
                resume: row.querySelector('.resume-status')?.textContent || ''
            });
        });

        return {
            department: document.querySelector('.department-name')?.textContent || '',
            reportDate: new Date().toISOString(),
            totalStudents: studentRows.length,
            students: students,
            statistics: this.calculateDepartmentStats()
        };
    }

    downloadExportFile(data, format, department) {
        // In real implementation, this would create and download the file
        console.log(`Downloading ${format} file for ${department}`, data);

        // Example for CSV export
        if (format === 'csv') {
            this.exportToCSV(data);
        }
    }

    exportToCSV(data) {
        let csvContent = "data:text/csv;charset=utf-8,";

        // Headers
        csvContent += "Student ID,Name,Year,Attendance,Resume Status\n";

        // Data rows
        data.students.forEach(student => {
            csvContent += `"${student.id}","${student.name}","${student.year}","${student.attendance}","${student.resume}"\n`;
        });

        const encodedUri = encodeURI(csvContent);
        const link = document.createElement("a");
        link.setAttribute("href", encodedUri);
        link.setAttribute("download", `${data.department}_students.csv`);
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
    }

    printDepartmentReport() {
        window.ClassVault?.showNotification('Preparing department report for printing...', 'info');

        // Add print-specific styles
        this.addPrintStyles();

        // Trigger print
        setTimeout(() => {
            window.print();
        }, 500);
    }

    addPrintStyles() {
        const style = document.createElement('style');
        style.innerHTML = `
            @media print {
                .btn, .navbar, .sidebar, footer, .no-print {
                    display: none !important;
                }
                .card {
                    break-inside: avoid;
                    border: 1px solid #000 !important;
                }
                .table {
                    font-size: 12px;
                }
            }
        `;
        document.head.appendChild(style);
    }

    setupEventListeners() {
        // Student detail view
        const viewButtons = document.querySelectorAll('[data-view-student]');
        viewButtons.forEach(button => {
            button.addEventListener('click', (e) => {
                const studentId = e.target.getAttribute('data-student-id');
                this.viewStudentDetails(studentId);
            });
        });

        // Bulk operations
        const bulkSelect = document.getElementById('bulkSelectAll');
        if (bulkSelect) {
            bulkSelect.addEventListener('change', (e) => {
                this.toggleBulkSelection(e.target.checked);
            });
        }

        // Refresh data
        const refreshBtn = document.querySelector('[data-refresh-data]');
        if (refreshBtn) {
            refreshBtn.addEventListener('click', () => {
                this.refreshDepartmentData();
            });
        }
    }

    viewStudentDetails(studentId) {
        window.ClassVault?.showNotification(`Loading details for student ${studentId}...`, 'info');

        // In real implementation, this would navigate to student details page
        // window.location.href = `/hod/student/${studentId}`;

        // For now, show a modal or alert
        console.log(`Viewing details for student: ${studentId}`);
    }

    toggleBulkSelection(selectAll) {
        const checkboxes = document.querySelectorAll('.student-checkbox');
        checkboxes.forEach(checkbox => {
            checkbox.checked = selectAll;
        });
    }

    refreshDepartmentData() {
        window.ClassVault?.showNotification('Refreshing department data...', 'info');

        // Simulate data refresh
        setTimeout(() => {
            this.calculateDepartmentStats();
            this.setupPerformanceMetrics();
            window.ClassVault?.showNotification('Department data refreshed successfully', 'success');
        }, 1000);
    }

    generateDepartmentReport(reportType) {
        const reports = {
            'academic': 'Academic Performance Report',
            'attendance': 'Attendance Analysis Report',
            'resume': 'Resume Completion Report',
            'comprehensive': 'Comprehensive Department Report'
        };

        const reportName = reports[reportType] || 'Department Report';
        window.ClassVault?.showNotification(`Generating ${reportName}...`, 'info');

        // Simulate report generation
        setTimeout(() => {
            const reportData = this.generateReportData(reportType);
            window.ClassVault?.showNotification(`${reportName} generated successfully`, 'success');
            this.displayReportPreview(reportData, reportName);
        }, 2000);
    }

    generateReportData(reportType) {
        const baseData = this.prepareExportData();

        const reportTemplates = {
            academic: {
                title: 'Academic Performance Report',
                sections: ['Overall Performance', 'Top Performers', 'Areas for Improvement']
            },
            attendance: {
                title: 'Attendance Analysis Report',
                sections: ['Attendance Trends', 'Irregular Students', 'Recommendations']
            },
            resume: {
                title: 'Resume Completion Report',
                sections: ['Completion Status', 'Pending Students', 'Action Plan']
            },
            comprehensive: {
                title: 'Comprehensive Department Report',
                sections: ['Executive Summary', 'Academic Performance', 'Attendance', 'Co-curricular', 'Recommendations']
            }
        };

        return {
            ...baseData,
            ...reportTemplates[reportType],
            generatedAt: new Date().toLocaleString(),
            generatedBy: 'HOD Dashboard'
        };
    }

    displayReportPreview(reportData, reportName) {
        // In real implementation, this would show a modal with report preview
        console.log(`Report Preview: ${reportName}`, reportData);

        // For now, show an alert with report summary
        alert(`Report: ${reportName}\nGenerated: ${reportData.generatedAt}\nStudents: ${reportData.totalStudents}`);
    }

    // Analytics tracking
    trackHODActivity(action) {
        const activityData = {
            action: action,
            department: document.querySelector('.department-name')?.textContent || '',
            timestamp: new Date().toISOString(),
            userType: 'hod'
        };
        console.log('HOD Activity:', activityData);
    }
}

// Initialize HOD dashboard
document.addEventListener('DOMContentLoaded', function() {
    window.HODDashboard = new HODDashboard();

    // Track HOD page views
    if (window.HODDashboard) {
        window.HODDashboard.trackHODActivity('page_view');
    }
});