export async function getGreeting(signal: AbortSignal): Promise<string> {
  const response = await fetch('/api/greeting', { signal })
  if (!response.ok) {
    throw new Error(`Greeting request failed (HTTP ${response.status}). Please retry.`)
  }

  let data: unknown
  try {
    data = await response.json()
  } catch (cause) {
    throw new Error('Invalid API response: expected JSON.', { cause })
  }
  if (
    typeof data !== 'object' || data === null ||
    !('message' in data) || typeof data.message !== 'string' ||
    data.message.trim() === ''
  ) {
    throw new Error('Invalid API response: expected a greeting message.')
  }
  return data.message
}
