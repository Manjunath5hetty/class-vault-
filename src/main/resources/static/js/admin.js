// Admin Dashboard JavaScript
class AdminDashboard {
    constructor() {
        this.init();
    }

    init() {
        this.setupUserManagement();
        this.setupSystemReports();
        this.setupBulkOperations();
        this.setupSystemMonitoring();
        this.setupDataExport();
        this.setupEventListeners();
    }

    setupUserManagement() {
        // User search and filtering
        this.setupUserSearch();

        // User status toggling
        this.setupUserStatusManagement();

        // Bulk user operations
        this.setupBulkUserActions();
    }

    setupUserSearch() {
        const searchInput = document.getElementById('userSearch');
        if (searchInput) {
            const searchHandler = window.ClassVault?.debounce(() => {
                this.filterUsers(searchInput.value);
            }, 300);

            searchInput.addEventListener('input', searchHandler);
        }

        // Role filter
        const roleFilter = document.getElementById('roleFilter');
        if (roleFilter) {
            roleFilter.addEventListener('change', () => {
                this.applyUserFilters();
            });
        }

        // Status filter
        const statusFilter = document.getElementById('statusFilter');
        if (statusFilter) {
            statusFilter.addEventListener('change', () => {
                this.applyUserFilters();
            });
        }
    }

    filterUsers(searchTerm) {
        const userRows = document.querySelectorAll('.user-row');
        const searchLower = searchTerm.toLowerCase();

        userRows.forEach(row => {
            const userName = row.querySelector('.user-name')?.textContent.toLowerCase() || '';
            const username = row.querySelector('.user-username')?.textContent.toLowerCase() || '';
            const userRole = row.querySelector('.user-role')?.textContent.toLowerCase() || '';

            if (userName.includes(searchLower) ||
                username.includes(searchLower) ||
                userRole.includes(searchLower)) {
                row.style.display = '';
            } else {
                row.style.display = 'none';
            }
        });
    }

    applyUserFilters() {
        const searchTerm = document.getElementById('userSearch')?.value.toLowerCase() || '';
        const roleFilter = document.getElementById('roleFilter')?.value || '';
        const statusFilter = document.getElementById('statusFilter')?.value || '';

        const userRows = document.querySelectorAll('.user-row');

        userRows.forEach(row => {
            const userName = row.querySelector('.user-name')?.textContent.toLowerCase() || '';
            const userRole = row.querySelector('.user-role')?.textContent || '';
            const userStatus = row.querySelector('.user-status')?.textContent || '';

            const matchesSearch = !searchTerm || userName.includes(searchTerm);
            const matchesRole = !roleFilter || userRole === roleFilter;
            const matchesStatus = !statusFilter || userStatus === statusFilter;

            if (matchesSearch && matchesRole && matchesStatus) {
                row.style.display = '';
            } else {
                row.style.display = 'none';
            }
        });
    }

    setupUserStatusManagement() {
        const toggleButtons = document.querySelectorAll('[data-toggle-user]');
        toggleButtons.forEach(button => {
            button.addEventListener('click', (e) => {
                const userId = e.target.getAttribute('data-user-id');
                const currentStatus = e.target.getAttribute('data-current-status');
                this.toggleUserStatus(userId, currentStatus);
            });
        });
    }

    async toggleUserStatus(userId, currentStatus) {
        const newStatus = currentStatus === 'Active' ? 'Inactive' : 'Active';
        const confirmMessage = `Are you sure you want to ${newStatus.toLowerCase()} this user?`;

        if (!confirm(confirmMessage)) {
            return;
        }

        window.ClassVault?.showNotification(`Updating user status to ${newStatus}...`, 'info');

        try {
            // Simulate API call
            await this.updateUserStatusAPI(userId, newStatus);

            // Update UI
            this.updateUserStatusUI(userId, newStatus);
            window.ClassVault?.showNotification(`User status updated to ${newStatus}`, 'success');
        } catch (error) {
            window.ClassVault?.showNotification('Failed to update user status', 'error');
        }
    }

    async updateUserStatusAPI(userId, status) {
        // Simulate API call
        return new Promise((resolve) => {
            setTimeout(() => {
                console.log(`User ${userId} status updated to: ${status}`);
                resolve(true);
            }, 1000);
        });
    }

    updateUserStatusUI(userId, newStatus) {
        const userRow = document.querySelector(`[data-user-id="${userId}"]`).closest('.user-row');
        if (userRow) {
            const statusBadge = userRow.querySelector('.user-status');
            const toggleButton = userRow.querySelector('[data-toggle-user]');

            if (statusBadge) {
                statusBadge.textContent = newStatus;
                statusBadge.className = `user-status badge ${newStatus === 'Active' ? 'bg-success' : 'bg-secondary'}`;
            }

            if (toggleButton) {
                toggleButton.textContent = newStatus === 'Active' ? 'Deactivate' : 'Activate';
                toggleButton.setAttribute('data-current-status', newStatus);
                toggleButton.className = `btn btn-sm ${newStatus === 'Active' ? 'btn-outline-warning' : 'btn-outline-success'}`;
            }
        }
    }

    setupBulkUserActions() {
        const bulkSelect = document.getElementById('bulkUserSelect');
        if (bulkSelect) {
            bulkSelect.addEventListener('change', (e) => {
                this.toggleAllUsers(e.target.checked);
            });
        }

        const bulkActionBtn = document.getElementById('bulkUserAction');
        if (bulkActionBtn) {
            bulkActionBtn.addEventListener('click', () => {
                this.performBulkUserAction();
            });
        }
    }

    toggleAllUsers(selectAll) {
        const checkboxes = document.querySelectorAll('.user-checkbox');
        checkboxes.forEach(checkbox => {
            checkbox.checked = selectAll;
        });
    }

    performBulkUserAction() {
        const selectedUsers = this.getSelectedUsers();
        if (selectedUsers.length === 0) {
            window.ClassVault?.showNotification('Please select users to perform bulk action', 'warning');
            return;
        }

        const action = document.getElementById('bulkActionSelect')?.value;
        if (!action) {
            window.ClassVault?.showNotification('Please select an action', 'warning');
            return;
        }

        const confirmMessage = `Are you sure you want to ${action} ${selectedUsers.length} user(s)?`;
        if (!confirm(confirmMessage)) {
            return;
        }

        this.executeBulkAction(selectedUsers, action);
    }

    getSelectedUsers() {
        const selected = [];
        const checkboxes = document.querySelectorAll('.user-checkbox:checked');

        checkboxes.forEach(checkbox => {
            const userId = checkbox.getAttribute('data-user-id');
            if (userId) {
                selected.push(userId);
            }
        });

        return selected;
    }

    async executeBulkAction(userIds, action) {
        window.ClassVault?.showNotification(`Performing ${action} on ${userIds.length} users...`, 'info');

        try {
            // Simulate bulk action
            await this.performBulkActionAPI(userIds, action);

            window.ClassVault?.showNotification(`Bulk ${action} completed successfully`, 'success');

            // Refresh the page or update UI
            setTimeout(() => {
                window.location.reload();
            }, 1000);
        } catch (error) {
            window.ClassVault?.showNotification('Bulk action failed', 'error');
        }
    }

    async performBulkActionAPI(userIds, action) {
        return new Promise((resolve) => {
            setTimeout(() => {
                console.log(`Bulk ${action} performed on users:`, userIds);
                resolve(true);
            }, 2000);
        });
    }

    setupSystemReports() {
        this.initializeSystemAnalytics();
        this.setupReportGeneration();
        this.setupRealTimeMonitoring();
    }

    initializeSystemAnalytics() {
        // Calculate system statistics
        const stats = this.calculateSystemStats();
        this.updateSystemStatsDisplay(stats);

        // Initialize system charts
        this.initializeSystemCharts();
    }

    calculateSystemStats() {
        const userRows = document.querySelectorAll('.user-row');
        const studentRows = document.querySelectorAll('.student-row');
        const facultyRows = document.querySelectorAll('.faculty-row');

        return {
            totalUsers: userRows.length,
            activeUsers: document.querySelectorAll('.user-status.bg-success').length,
            totalStudents: studentRows.length,
            totalFaculty: facultyRows.length,
            systemUptime: '99.8%',
            storageUsed: this.calculateStorageUsage(),
            recentActivity: this.getRecentActivity()
        };
    }

    calculateStorageUsage() {
        // Simulate storage calculation
        const totalStorage = 1024; // 1GB in MB
        const usedStorage = Math.floor(Math.random() * 800) + 100; // Random between 100-900MB
        const percentage = (usedStorage / totalStorage * 100).toFixed(1);

        return {
            used: usedStorage,
            total: totalStorage,
            percentage: percentage,
            formatted: `${usedStorage}MB / ${totalStorage}MB (${percentage}%)`
        };
    }

    getRecentActivity() {
        // Simulate recent activity
        return [
            'New student registration - John Doe',
            'Faculty member updated marks',
            'System backup completed',
            'HOD generated department report'
        ];
    }

    updateSystemStatsDisplay(stats) {
        // Update various stat elements
        Object.keys(stats).forEach(stat => {
            const element = document.getElementById(`${stat}Stat`);
            if (element) {
                if (typeof stats[stat] === 'object') {
                    element.textContent = stats[stat].formatted || JSON.stringify(stats[stat]);
                } else {
                    element.textContent = stats[stat];
                }
            }
        });
    }

    initializeSystemCharts() {
        // Initialize system performance charts
        this.createUserDistributionChart();
        this.createSystemPerformanceChart();
        this.createStorageUsageChart();
    }

    createUserDistributionChart() {
        console.log('Creating user distribution chart...');
        // Chart.js implementation would go here
    }

    createSystemPerformanceChart() {
        console.log('Creating system performance chart...');
    }

    createStorageUsageChart() {
        console.log('Creating storage usage chart...');
    }

    setupReportGeneration() {
        const reportButtons = document.querySelectorAll('[data-generate-report]');
        reportButtons.forEach(button => {
            button.addEventListener('click', () => {
                const reportType = button.getAttribute('data-generate-report');
                this.generateSystemReport(reportType);
            });
        });
    }

    generateSystemReport(reportType) {
        const reports = {
            'user-activity': 'User Activity Report',
            'system-performance': 'System Performance Report',
            'storage-analysis': 'Storage Analysis Report',
            'comprehensive': 'Comprehensive System Report'
        };

        const reportName = reports[reportType] || 'System Report';
        window.ClassVault?.showNotification(`Generating ${reportName}...`, 'info');

        setTimeout(() => {
            const reportData = this.generateReportData(reportType);
            window.ClassVault?.showNotification(`${reportName} generated successfully`, 'success');
            this.downloadSystemReport(reportData, reportType);
        }, 2000);
    }

    generateReportData(reportType) {
        const baseData = this.calculateSystemStats();

        return {
            reportType: reportType,
            generatedAt: new Date().toISOString(),
            systemStats: baseData,
            recommendations: this.generateRecommendations(baseData)
        };
    }

    generateRecommendations(stats) {
        const recommendations = [];

        if (stats.storageUsed.percentage > 80) {
            recommendations.push('Consider cleaning up old files or increasing storage capacity');
        }

        if (stats.activeUsers / stats.totalUsers < 0.7) {
            recommendations.push('Review inactive user accounts and consider archiving');
        }

        return recommendations.length > 0 ? recommendations : ['System is operating optimally'];
    }

    downloadSystemReport(reportData, reportType) {
        // Create and download report
        const blob = new Blob([JSON.stringify(reportData, null, 2)], { type: 'application/json' });
        const url = URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `system_report_${reportType}_${new Date().toISOString().split('T')[0]}.json`;
        link.click();
        URL.revokeObjectURL(url);
    }

    setupSystemMonitoring() {
        // Start real-time monitoring
        this.startSystemMonitoring();

        // Setup alert system
        this.setupAlertSystem();
    }

    startSystemMonitoring() {
        // Simulate real-time monitoring
        setInterval(() => {
            this.updateRealTimeStats();
        }, 30000); // Update every 30 seconds
    }

    updateRealTimeStats() {
        const stats = this.calculateSystemStats();
        this.updateSystemStatsDisplay(stats);

        // Check for alerts
        this.checkSystemAlerts(stats);
    }

    setupAlertSystem() {
        // Initialize alert system
        console.log('Alert system initialized');
    }

    checkSystemAlerts(stats) {
        const alerts = [];

        if (stats.storageUsed.percentage > 85) {
            alerts.push({
                type: 'warning',
                message: 'Storage usage is high',
                details: `Current usage: ${stats.storageUsed.percentage}%`
            });
        }

        if (alerts.length > 0) {
            this.showSystemAlerts(alerts);
        }
    }

    showSystemAlerts(alerts) {
        alerts.forEach(alert => {
            window.ClassVault?.showNotification(`${alert.message}: ${alert.details}`, alert.type);
        });
    }

    setupDataExport() {
        const exportButtons = document.querySelectorAll('[data-export-data]');
        exportButtons.forEach(button => {
            button.addEventListener('click', () => {
                const dataType = button.getAttribute('data-export-data');
                this.exportSystemData(dataType);
            });
        });
    }

    exportSystemData(dataType) {
        window.ClassVault?.showNotification(`Exporting ${dataType} data...`, 'info');

        setTimeout(() => {
            const data = this.prepareExportData(dataType);
            this.downloadExport(data, dataType);
            window.ClassVault?.showNotification(`${dataType} data exported successfully`, 'success');
        }, 1500);
    }

    prepareExportData(dataType) {
        switch (dataType) {
            case 'users':
                return this.exportUsersData();
            case 'students':
                return this.exportStudentsData();
            case 'faculty':
                return this.exportFacultyData();
            case 'system':
                return this.exportSystemConfig();
            default:
                return {};
        }
    }

    exportUsersData() {
        const users = [];
        const userRows = document.querySelectorAll('.user-row');

        userRows.forEach(row => {
            users.push({
                id: row.querySelector('.user-id')?.textContent || '',
                username: row.querySelector('.user-username')?.textContent || '',
                name: row.querySelector('.user-name')?.textContent || '',
                role: row.querySelector('.user-role')?.textContent || '',
                status: row.querySelector('.user-status')?.textContent || ''
            });
        });

        return users;
    }

    exportStudentsData() {
        // Similar implementation for students
        return { students: [] };
    }

    exportFacultyData() {
        // Similar implementation for faculty
        return { faculty: [] };
    }

    exportSystemConfig() {
        return {
            exportDate: new Date().toISOString(),
            systemVersion: '1.0.0',
            configuration: this.getSystemConfig()
        };
    }

    getSystemConfig() {
        return {
            maxFileSize: '10MB',
            allowedFileTypes: ['PDF', 'DOC', 'DOCX', 'JPEG', 'PNG'],
            userRoles: ['STUDENT', 'FACULTY', 'HOD', 'ADMIN'],
            security: {
                passwordMinLength: 6,
                sessionTimeout: 30
            }
        };
    }

    downloadExport(data, dataType) {
        const blob = new Blob([JSON.stringify(data, null, 2)], { type: 'application/json' });
        const url = URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `${dataType}_export_${new Date().toISOString().split('T')[0]}.json`;
        link.click();
        URL.revokeObjectURL(url);
    }

    setupEventListeners() {
        // System maintenance actions
        const maintenanceButtons = document.querySelectorAll('[data-maintenance-action]');
        maintenanceButtons.forEach(button => {
            button.addEventListener('click', (e) => {
                const action = e.target.getAttribute('data-maintenance-action');
                this.performMaintenanceAction(action);
            });
        });

        // Quick actions
        const quickActionButtons = document.querySelectorAll('[data-quick-action]');
        quickActionButtons.forEach(button => {
            button.addEventListener('click', (e) => {
                const action = e.target.getAttribute('data-quick-action');
                this.performQuickAction(action);
            });
        });
    }

    performMaintenanceAction(action) {
        const actions = {
            'backup': 'System Backup',
            'cleanup': 'Data Cleanup',
            'optimize': 'Database Optimization',
            'audit': 'Security Audit'
        };

        const actionName = actions[action] || 'Maintenance Action';
        window.ClassVault?.showNotification(`Starting ${actionName}...`, 'info');

        setTimeout(() => {
            window.ClassVault?.showNotification(`${actionName} completed successfully`, 'success');
        }, 3000);
    }

    performQuickAction(action) {
        switch (action) {
            case 'add-user':
                window.location.href = '/register';
                break;
            case 'view-logs':
                this.viewSystemLogs();
                break;
            case 'system-settings':
                this.openSystemSettings();
                break;
            default:
                console.log('Quick action:', action);
        }
    }

    viewSystemLogs() {
        window.ClassVault?.showNotification('Opening system logs...', 'info');
        // Implementation for viewing system logs
    }

    openSystemSettings() {
        window.ClassVault?.showNotification('Opening system settings...', 'info');
        // Implementation for system settings modal
    }

    // Admin activity tracking
    trackAdminActivity(action, details = {}) {
        const activityData = {
            action: action,
            details: details,
            timestamp: new Date().toISOString(),
            userType: 'admin'
        };
        console.log('Admin Activity:', activityData);
    }
}

// Initialize admin dashboard
document.addEventListener('DOMContentLoaded', function() {
    window.AdminDashboard = new AdminDashboard();

    // Track admin page views
    if (window.AdminDashboard) {
        window.AdminDashboard.trackAdminActivity('page_view');
    }
});