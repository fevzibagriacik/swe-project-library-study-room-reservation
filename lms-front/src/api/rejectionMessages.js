// Readable messages for REQ-S-22 reason codes, matching docs/10-ui-design.md Section 5.
// Messages state the reason only and never suggest another place or time (SQ-04).

export function formatRejectionReason(reason, context = {}) {
  const place = context.place || 'This place'
  const date = context.date || 'this date'
  const hours = context.hours || 'this time'
  const capacity = context.capacity || ''
  const isGroupRoom = context.placeType === 'GROUP_ROOM'

  switch (reason) {
    case 'MISSING_PLACE':
      return 'Choose a place.'
    case 'MISSING_TIME':
      return 'Choose a start and an end time.'
    case 'NOT_FULL_HOUR':
      return 'A booking starts and ends on a full hour, for example 10:00–12:00.'
    case 'INVALID_DURATION':
      return 'A booking lasts 1, 2 or 3 hours.'
    case 'OUTSIDE_OPENING_HOURS':
      return 'The library is open 08:00–22:00. The booking must be inside these hours on one day.'
    case 'OUTSIDE_BOOKING_WINDOW':
      return 'You can book for today and the next 13 days.'
    case 'ENDED':
      return 'This time has already passed.'
    case 'INVALID_GROUP_SIZE':
      return `${place} is for ${capacity} people. List exactly ${capacity} people, you included.`
    case 'INVALID_GROUP_MEMBER':
      return 'Every group member needs a name and a valid email.'
    case 'DUPLICATE_GROUP_MEMBER':
      return 'Each email can be listed only once.'
    case 'NOT_A_MEMBER':
      return 'Every group member must be a registered library member. One of the emails is not.'
    case 'DAILY_LIMIT':
      return isGroupRoom
        ? `Each person can book at most 3 hours per day. With this booking you or a group member would have more than 3 hours on ${date}.`
        : `You can book at most 3 hours per day. With this booking you would have more than 3 hours on ${date}.`
    case 'DAILY_BOOKING_COUNT':
      return isGroupRoom
        ? 'Each person can make at most 2 bookings for this day. You or a group member already has 2 bookings.'
        : 'You can make at most 2 bookings for this day.'
    case 'MEMBER_BLOCKED':
      return 'Your account is blocked, or the account of a group member is blocked. Please ask at the front desk.'
    case 'CLOSED_DAY':
      return `The library is closed on ${date}.`
    case 'PLACE_CLOSED':
      return `${place} is closed for maintenance at this time.`
    case 'OVERLAP':
      return `${place} is already booked for part of ${hours}.`
    case 'MEMBER_OVERLAP':
      return 'You or a group member already have a booking at this time. A person can use only one place at a time.'
    case 'NOT_AUTHORIZED':
      return 'You can cancel only your own bookings and the group bookings you are listed in.'
    case 'NOT_CANCELLABLE':
      return 'This booking can no longer be cancelled. It has ended or was already cancelled.'
    case 'MISSING_LIMIT_CHOICE':
      return 'Choose whether the hours count toward the daily limit.'
    case 'PAST_DAY':
      return 'A past day cannot be entered as closed.'
    case 'ALREADY_CLOSED':
      return 'This day is already entered as closed.'
    case 'MISSING_REASON':
      return 'Please enter a reason.'
    case 'INVALID_CLOSURE':
      return 'A closure must start and end on full hours, end after it starts and not start in the past.'
    default:
      return reason
        ? `Request could not be completed (${reason}).`
        : 'Request could not be completed.'
  }
}
