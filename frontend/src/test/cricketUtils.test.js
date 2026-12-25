import { describe, expect, it } from 'vitest';
import { formatScore, getBallBadgeClass, getMatchStatusLabel } from '../utils/cricket';
import { extractApiError } from '../utils/formatters';

describe('cricket utils', () => {
  it('maps ball badges to expected styles', () => {
    expect(getBallBadgeClass('W')).toContain('ball-chip-wicket');
    expect(getBallBadgeClass('6')).toContain('ball-chip-six');
    expect(getBallBadgeClass('4')).toContain('ball-chip-four');
    expect(getBallBadgeClass('WD')).toContain('ball-chip-extra');
    expect(getBallBadgeClass('0')).toContain('ball-chip-dot');
    expect(getBallBadgeClass('2')).toContain('ball-chip-run');
  });

  it('formats scores and statuses accurately', () => {
    expect(formatScore(142, 4, '16.3')).toBe('142/4 (16.3)');
    expect(getMatchStatusLabel('LIVE')).toBe('LIVE');
    expect(getMatchStatusLabel('COMPLETED')).toBe('COMPLETED');
  });

  it('extracts API error messages cleanly', () => {
    expect(
      extractApiError({ response: { data: { message: 'Message rejected' } } })
    ).toBe('Message rejected');
    expect(extractApiError({ message: 'Network Error' })).toContain('Unable to reach');
  });
});
