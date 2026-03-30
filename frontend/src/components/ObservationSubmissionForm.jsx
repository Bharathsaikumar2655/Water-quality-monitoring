import { useState } from 'react';
import { apiRequest, getErrorMessage } from '../utils/api';
import { theme, getButtonStyle, getInputStyle, getCardStyle } from '../styles/theme';
import ErrorBanner from './ErrorBanner';

export default function ObservationSubmissionForm({ baseUrl, authorityId, onSuccess }) {
  const [formData, setFormData] = useState({
    citizenId: '',
    postcode: '',
    temperature: '',
    ph: '',
    alkalinity: '',
    turbidity: '',
    observations: '',
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(false);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value,
    }));
    // Clear error when user starts typing
    if (error) setError(null);
    if (success) setSuccess(false);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);
    setSuccess(false);
    setLoading(true);

    // Validation
    if (!formData.citizenId.trim()) {
      setError('Citizen ID is required');
      setLoading(false);
      return;
    }

    if (!formData.postcode.trim()) {
      setError('Postcode is required');
      setLoading(false);
      return;
    }

    // Build request body - Authority-D and Authority-E use different formats
    let requestBody;
    let endpoint;

    if (authorityId === 'd') {
      // Authority-D format: nested measurements object with specific field names
      requestBody = {
        citizenId: formData.citizenId.trim(),
        postcode: formData.postcode.trim(),
      };

      // Build measurements object for Authority-D
      const measurements = {};
      if (formData.temperature.trim()) {
        const temp = parseFloat(formData.temperature);
        if (!isNaN(temp)) {
          measurements.temperatureCelsius = temp;
        }
      }
      if (formData.ph.trim()) {
        const ph = parseFloat(formData.ph);
        if (!isNaN(ph)) {
          measurements.ph = ph;
        }
      }
      if (formData.alkalinity.trim()) {
        const alk = parseFloat(formData.alkalinity);
        if (!isNaN(alk)) {
          measurements.alkalinityMgPerL = alk;
        }
      }
      if (formData.turbidity.trim()) {
        const turb = parseFloat(formData.turbidity);
        if (!isNaN(turb)) {
          measurements.turbidityNtu = turb;
        }
      }
      if (Object.keys(measurements).length > 0) {
        requestBody.measurements = measurements;
      }

      // Add observations if provided
      if (formData.observations.trim()) {
        const obsArray = formData.observations
          .split(/[,\n]/)
          .map(o => o.trim())
          .filter(o => o.length > 0);
        if (obsArray.length > 0) {
          requestBody.observations = obsArray;
        }
      }

      endpoint = `${baseUrl}/api/observations`;
    } else if (authorityId === 'e') {
      // Authority-E format: nested measurements object with standard field names
      requestBody = {
        postcode: formData.postcode.trim(),
      };

      // Build measurements object for Authority-E
      const measurements = {};
      if (formData.temperature.trim()) {
        const temp = parseFloat(formData.temperature);
        if (!isNaN(temp)) {
          measurements.temperature = temp;
        }
      }
      if (formData.ph.trim()) {
        const ph = parseFloat(formData.ph);
        if (!isNaN(ph)) {
          measurements.ph = ph;
        }
      }
      if (formData.alkalinity.trim()) {
        const alk = parseFloat(formData.alkalinity);
        if (!isNaN(alk)) {
          measurements.alkalinity = alk;
        }
      }
      if (formData.turbidity.trim()) {
        const turb = parseFloat(formData.turbidity);
        if (!isNaN(turb)) {
          measurements.turbidity = turb;
        }
      }
      if (Object.keys(measurements).length > 0) {
        requestBody.measurements = measurements;
      }

      // Add observations if provided
      if (formData.observations.trim()) {
        const obsArray = formData.observations
          .split(/[,\n]/)
          .map(o => o.trim())
          .filter(o => o.length > 0);
        if (obsArray.length > 0) {
          requestBody.observations = obsArray;
        }
      }

      // Authority-E uses citizen-specific endpoint for existing citizens
      endpoint = `${baseUrl}/api/crowdsourced/observations/citizen/${formData.citizenId.trim()}`;
    } else {
      // Other authorities: flat format
      requestBody = {
        citizenId: formData.citizenId.trim(),
        postcode: formData.postcode.trim(),
      };

      // Add measurements if provided
      if (formData.temperature.trim()) {
        const temp = parseFloat(formData.temperature);
        if (!isNaN(temp)) {
          requestBody.temperature = temp;
        }
      }

      if (formData.ph.trim()) {
        const ph = parseFloat(formData.ph);
        if (!isNaN(ph)) {
          requestBody.ph = ph;
        }
      }

      if (formData.alkalinity.trim()) {
        const alk = parseFloat(formData.alkalinity);
        if (!isNaN(alk)) {
          requestBody.alkalinity = alk;
        }
      }

      if (formData.turbidity.trim()) {
        const turb = parseFloat(formData.turbidity);
        if (!isNaN(turb)) {
          requestBody.turbidity = turb;
        }
      }

      // Add observations if provided
      if (formData.observations.trim()) {
        const obsArray = formData.observations
          .split(/[,\n]/)
          .map(o => o.trim())
          .filter(o => o.length > 0);
        if (obsArray.length > 0) {
          requestBody.observations = obsArray;
        }
      }

      endpoint = `${baseUrl}/api/crowdsourced/submit`;
    }

    try {
      const { data } = await apiRequest(endpoint, {
        method: 'POST',
        body: JSON.stringify(requestBody),
      });

      setSuccess(true);
      
      // Reset form
      setFormData({
        citizenId: '',
        postcode: '',
        temperature: '',
        ph: '',
        alkalinity: '',
        turbidity: '',
        observations: '',
      });

      // Notify parent component to refresh data
      if (onSuccess) {
        setTimeout(() => {
          onSuccess();
        }, 1000);
      }
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  const inputStyle = getInputStyle();
  const buttonStyle = getButtonStyle('primary');

  return (
    <div style={{
      ...getCardStyle(false),
      maxWidth: '800px',
      margin: '0 auto',
    }}>
      <div style={{
        backgroundColor: theme.colors.gray50,
        padding: theme.spacing.lg,
        borderBottom: `1px solid ${theme.colors.borderLight}`,
        fontWeight: '600',
        color: theme.colors.textPrimary,
        fontSize: '1.125rem',
      }}>
        Submit New Observation
      </div>

      <div style={{ padding: theme.spacing.xl }}>
        {success && (
          <div style={{
            backgroundColor: '#d1fae5',
            border: `1px solid ${theme.colors.success}`,
            borderRadius: theme.borderRadius.md,
            padding: theme.spacing.md,
            marginBottom: theme.spacing.lg,
            color: theme.colors.secondaryDark,
          }}>
            ✓ Observation submitted successfully! Refreshing dashboard...
          </div>
        )}

        <ErrorBanner error={error} onDismiss={() => setError(null)} />

        <form onSubmit={handleSubmit}>
          <div style={{ display: 'grid', gap: theme.spacing.lg }}>
            {/* Required Fields */}
            <div style={{
              display: 'grid',
              gridTemplateColumns: 'repeat(auto-fit, minmax(250px, 1fr))',
              gap: theme.spacing.lg,
            }}>
              <div>
                <label style={{
                  display: 'block',
                  marginBottom: theme.spacing.sm,
                  fontWeight: '600',
                  color: theme.colors.textPrimary,
                  fontSize: '0.9375rem',
                }}>
                  Citizen ID <span style={{ color: theme.colors.danger }}>*</span>
                </label>
                <input
                  type="text"
                  name="citizenId"
                  value={formData.citizenId}
                  onChange={handleChange}
                  required
                  placeholder="e.g., user123"
                  style={inputStyle}
                />
              </div>

              <div>
                <label style={{
                  display: 'block',
                  marginBottom: theme.spacing.sm,
                  fontWeight: '600',
                  color: theme.colors.textPrimary,
                  fontSize: '0.9375rem',
                }}>
                  Postcode <span style={{ color: theme.colors.danger }}>*</span>
                </label>
                <input
                  type="text"
                  name="postcode"
                  value={formData.postcode}
                  onChange={handleChange}
                  required
                  placeholder="e.g., SW1A 1AA"
                  style={inputStyle}
                />
              </div>
            </div>

            {/* Measurements Section */}
            <div>
              <h3 style={{
                marginBottom: theme.spacing.md,
                color: theme.colors.textPrimary,
                fontSize: '1rem',
                fontWeight: '600',
              }}>
                Measurements (Optional)
              </h3>
              <div style={{
                display: 'grid',
                gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))',
                gap: theme.spacing.lg,
              }}>
                <div>
                  <label style={{
                    display: 'block',
                    marginBottom: theme.spacing.sm,
                    fontWeight: '500',
                    color: theme.colors.textSecondary,
                    fontSize: '0.875rem',
                  }}>
                    Temperature (°C)
                  </label>
                  <input
                    type="number"
                    name="temperature"
                    value={formData.temperature}
                    onChange={handleChange}
                    step="0.1"
                    placeholder="e.g., 18.5"
                    style={inputStyle}
                  />
                </div>

                <div>
                  <label style={{
                    display: 'block',
                    marginBottom: theme.spacing.sm,
                    fontWeight: '500',
                    color: theme.colors.textSecondary,
                    fontSize: '0.875rem',
                  }}>
                    pH Level
                  </label>
                  <input
                    type="number"
                    name="ph"
                    value={formData.ph}
                    onChange={handleChange}
                    step="0.1"
                    min="0"
                    max="14"
                    placeholder="e.g., 7.2"
                    style={inputStyle}
                  />
                </div>

                <div>
                  <label style={{
                    display: 'block',
                    marginBottom: theme.spacing.sm,
                    fontWeight: '500',
                    color: theme.colors.textSecondary,
                    fontSize: '0.875rem',
                  }}>
                    Alkalinity (mg/L)
                  </label>
                  <input
                    type="number"
                    name="alkalinity"
                    value={formData.alkalinity}
                    onChange={handleChange}
                    step="0.1"
                    placeholder="e.g., 120.0"
                    style={inputStyle}
                  />
                </div>

                <div>
                  <label style={{
                    display: 'block',
                    marginBottom: theme.spacing.sm,
                    fontWeight: '500',
                    color: theme.colors.textSecondary,
                    fontSize: '0.875rem',
                  }}>
                    Turbidity (NTU)
                  </label>
                  <input
                    type="number"
                    name="turbidity"
                    value={formData.turbidity}
                    onChange={handleChange}
                    step="0.1"
                    placeholder="e.g., 1.5"
                    style={inputStyle}
                  />
                </div>
              </div>
            </div>

            {/* Observations Text */}
            <div>
              <label style={{
                display: 'block',
                marginBottom: theme.spacing.sm,
                fontWeight: '500',
                color: theme.colors.textSecondary,
                fontSize: '0.875rem',
              }}>
                Observations (Optional)
                <span style={{
                  fontSize: '0.75rem',
                  color: theme.colors.textTertiary,
                  marginLeft: theme.spacing.xs,
                }}>
                  - Separate multiple observations with commas or new lines
                </span>
              </label>
              <textarea
                name="observations"
                value={formData.observations}
                onChange={handleChange}
                placeholder="e.g., Clear water, Good quality&#10;or&#10;Foamy surface, Slight odor"
                style={{
                  ...inputStyle,
                  minHeight: '100px',
                  resize: 'vertical',
                  fontFamily: 'inherit',
                }}
              />
            </div>

            {/* Submit Button */}
            <button
              type="submit"
              disabled={loading || success}
              style={{
                ...buttonStyle,
                width: '100%',
              }}
            >
              {loading ? 'Submitting...' : success ? 'Submitted!' : 'Submit Observation'}
            </button>

            <p style={{
              margin: 0,
              fontSize: '0.875rem',
              color: theme.colors.textTertiary,
              textAlign: 'center',
            }}>
              <span style={{ color: theme.colors.danger }}>*</span> Required fields
            </p>
          </div>
        </form>
      </div>
    </div>
  );
}

