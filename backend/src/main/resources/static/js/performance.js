let cpuChart = null;

document.addEventListener('DOMContentLoaded', function() {
    const form = document.getElementById('performanceForm');
    form.addEventListener('submit', handleFormSubmit);
});

async function handleFormSubmit(event) {
    event.preventDefault();
    
    const formData = {
        ipAddress: document.getElementById('ipAddress').value,
        timePeriodMinutes: parseInt(document.getElementById('timePeriod').value),
        intervalMinutes: parseInt(document.getElementById('interval').value),
        protectInstance: false
    };
    
    setLoading(true);
    
    try {
        const response = await fetch('/api/performance/cpu', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(formData)
        });
        
        const data = await response.json();
        
        if (response.ok) {
            displaySuccess(data);
            if (data.cpuData && data.cpuData.length > 0) {
                displayChart(data.cpuData);
            } else {
                displayNoDataMessage();
            }
        } else {
            displayError(data);
        }
    } catch (error) {
        displayError({ message: 'Network error: ' + error.message });
    } finally {
        setLoading(false);
    }
}

function setLoading(loading) {
    const spinner = document.querySelector('.spinner-border');
    const button = document.querySelector('button[type="submit"]');
    
    if (loading) {
        spinner.style.display = 'inline-block';
        button.disabled = true;
    } else {
        spinner.style.display = 'none';
        button.disabled = false;
    }
}

function displaySuccess(data) {
    const statusCard = document.getElementById('statusCard');
    const statusMessage = document.getElementById('statusMessage');
    const instanceInfo = document.getElementById('instanceInfo');
    
    statusCard.style.display = 'block';
    statusMessage.innerHTML = `
        <div class="alert alert-success">
            <strong>Success!</strong> ${data.message}
        </div>
    `;
    
    let protectionStatus = data.instanceProtected ? 
        '<span class="badge bg-success">Protected</span>' : 
        '<span class="badge bg-secondary">Not Protected</span>';
    
    instanceInfo.innerHTML = `
        <div class="row">
            <div class="col-md-6">
                <strong>Instance ID:</strong> ${data.instanceId}<br>
                <strong>IP Address:</strong> ${data.ipAddress}
            </div>
            <div class="col-md-6">
                <strong>Protection Status:</strong> ${protectionStatus}<br>
                <strong>Data Points:</strong> ${data.cpuData ? data.cpuData.length : 0}
            </div>
        </div>
    `;
}

function displayError(data) {
    const statusCard = document.getElementById('statusCard');
    const statusMessage = document.getElementById('statusMessage');
    const instanceInfo = document.getElementById('instanceInfo');
    
    statusCard.style.display = 'block';
    statusMessage.innerHTML = `
        <div class="alert alert-danger">
            <strong>Error!</strong> ${data.message || 'An unknown error occurred'}
        </div>
    `;
    
    instanceInfo.innerHTML = '';
    document.getElementById('chartCard').style.display = 'none';
}

function displayNoDataMessage() {
    const statusCard = document.getElementById('statusCard');
    const statusMessage = document.getElementById('statusMessage');
    
    const noDataAlert = document.createElement('div');
    noDataAlert.className = 'alert alert-warning mt-3';
    noDataAlert.innerHTML = `
        <strong>No Data Available</strong> 
        There is no CPU utilization data for the specified time period. 
        This could mean the instance is new, stopped, or CloudWatch metrics are not yet available.
    `;
    
    statusMessage.appendChild(noDataAlert);
    document.getElementById('chartCard').style.display = 'none';
}

function displayChart(cpuData) {
    const chartCard = document.getElementById('chartCard');
    chartCard.style.display = 'block';
    
    const ctx = document.getElementById('cpuChart').getContext('2d');
    
    // Prepare data for Chart.js
    const labels = cpuData.map(point => new Date(point.timestamp).toLocaleString());
    const values = cpuData.map(point => point.cpuUtilization);
    
    // Calculate dynamic Y-axis max based on data
    const maxCpuValue = Math.max(...values);
    const yAxisMax = maxCpuValue > 90 ? 100 : (maxCpuValue > 50 ? Math.ceil(maxCpuValue * 1.2) : Math.ceil(maxCpuValue * 1.5));
    
    // Destroy existing chart if it exists
    if (cpuChart) {
        cpuChart.destroy();
    }
    
    // Create new chart with zoom and dynamic scaling
    cpuChart = new Chart(ctx, {
        type: 'line',
        data: {
            labels: labels,
            datasets: [{
                label: 'CPU Utilization (%)',
                data: values,
                borderColor: 'rgb(75, 192, 192)',
                backgroundColor: 'rgba(75, 192, 192, 0.2)',
                borderWidth: 2,
                fill: true,
                tension: 0.1,
                pointRadius: cpuData.length > 100 ? 1 : 3,
                pointHoverRadius: cpuData.length > 100 ? 3 : 5
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            interaction: {
                mode: 'index',
                intersect: false,
            },
            plugins: {
                title: {
                    display: true,
                    text: `CPU Utilization Over Time (${cpuData.length} data points)`
                },
                legend: {
                    display: true,
                    position: 'top'
                },
                tooltip: {
                    mode: 'index',
                    intersect: false,
                    callbacks: {
                        label: function(context) {
                            return `CPU: ${context.parsed.y.toFixed(2)}%`;
                        }
                    }
                },
                zoom: {
                    zoom: {
                        wheel: {
                            enabled: true,
                        },
                        pinch: {
                            enabled: true
                        },
                        mode: 'x',
                    },
                    pan: {
                        enabled: true,
                        mode: 'x',
                    }
                }
            },
            scales: {
                x: {
                    display: true,
                    title: {
                        display: true,
                        text: 'Time'
                    },
                    ticks: {
                        maxTicksLimit: Math.min(20, Math.max(5, Math.floor(cpuData.length / 10))),
                        autoSkip: true,
                        maxRotation: 45,
                        minRotation: 0
                    }
                },
                y: {
                    display: true,
                    title: {
                        display: true,
                        text: 'CPU Utilization (%)'
                    },
                    min: 0,
                    max: yAxisMax,
                    ticks: {
                        callback: function(value) {
                            return value + '%';
                        }
                    }
                }
            }
        }
    });
    
    // Add zoom controls
    addZoomControls();
}

function addZoomControls() {
    // Remove existing controls if any
    const existingControls = document.getElementById('zoomControls');
    if (existingControls) {
        existingControls.remove();
    }
    
    // Create zoom controls
    const controlsDiv = document.createElement('div');
    controlsDiv.id = 'zoomControls';
    controlsDiv.className = 'btn-group mt-3 mb-3';
    controlsDiv.role = 'group';
    controlsDiv.innerHTML = `
        <button type="button" class="btn btn-outline-secondary btn-sm" onclick="resetZoom()" title="Reset Zoom">
            <i class="bi bi-arrows-fullscreen"></i> Reset Zoom
        </button>
        <button type="button" class="btn btn-outline-secondary btn-sm" onclick="zoomIn()" title="Zoom In">
            <i class="bi bi-zoom-in"></i> Zoom In
        </button>
        <button type="button" class="btn btn-outline-secondary btn-sm" onclick="zoomOut()" title="Zoom Out">
            <i class="bi bi-zoom-out"></i> Zoom Out
        </button>
        <button type="button" class="btn btn-outline-secondary btn-sm" onclick="togglePanMode()" title="Toggle Pan Mode">
            <i class="bi bi-hand-index"></i> Pan
        </button>
    `;
    
    // Insert controls before the chart
    const chartContainer = document.querySelector('.chart-container');
    chartContainer.parentNode.insertBefore(controlsDiv, chartContainer);
}

function resetZoom() {
    if (cpuChart) {
        cpuChart.resetZoom();
    }
}

function zoomIn() {
    if (cpuChart) {
        cpuChart.zoom(1.1);
    }
}

function zoomOut() {
    if (cpuChart) {
        cpuChart.zoom(0.9);
    }
}

function togglePanMode() {
    if (cpuChart) {
        const panButton = event.target.closest('button');
        const isCurrentlyPanning = cpuChart.options.plugins.pan.enabled;
        
        cpuChart.options.plugins.pan.enabled = !isCurrentlyPanning;
        cpuChart.options.plugins.zoom.zoom.wheel.enabled = isCurrentlyPanning;
        
        if (cpuChart.options.plugins.pan.enabled) {
            panButton.classList.add('active');
            panButton.innerHTML = '<i class="bi bi-hand-index"></i> Panning';
        } else {
            panButton.classList.remove('active');
            panButton.innerHTML = '<i class="bi bi-hand-index"></i> Pan';
        }
    }
}
