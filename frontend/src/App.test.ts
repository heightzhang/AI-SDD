import { flushPromises, mount, type VueWrapper } from '@vue/test-utils'
import { nextTick } from 'vue'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import App from './App.vue'

describe('greeting page', () => {
  const fetchMock = vi.fn<typeof fetch>()
  let wrapper: VueWrapper | undefined

  beforeEach(() => {
    fetchMock.mockReset()
    vi.stubGlobal('fetch', fetchMock)
  })

  afterEach(() => {
    wrapper?.unmount()
    wrapper = undefined
    vi.useRealTimers()
    vi.unstubAllGlobals()
  })

  it('shows loading until the real response arrives and renders it as text', async () => {
    let respond!: (response: Response) => void
    fetchMock.mockReturnValue(new Promise((resolve) => { respond = resolve }))
    wrapper = mount(App)
    await nextTick()

    expect(wrapper.get('[role="status"]').text()).toContain('Loading')
    expect(wrapper.find('[role="alert"]').exists()).toBe(false)
    expect(fetchMock).toHaveBeenCalledWith('/api/greeting', expect.objectContaining({
      signal: expect.any(AbortSignal),
    }))

    respond(Response.json({ message: '<b>Hello, Vue!</b>' }))
    await flushPromises()

    expect(wrapper.text()).toContain('<b>Hello, Vue!</b>')
    expect(wrapper.find('b').exists()).toBe(false)
    expect(wrapper.text()).not.toContain('Loading')
  })

  it.each([
    ['HTTP error', () => Promise.resolve(new Response('Unavailable', { status: 503 }))],
    ['network failure', () => Promise.reject(new TypeError('Network unavailable'))],
    ['invalid JSON', () => Promise.resolve(new Response('not JSON'))],
    ['missing message', () => Promise.resolve(Response.json({}))],
    ['non-string message', () => Promise.resolve(Response.json({ message: 42 }))],
    ['empty message', () => Promise.resolve(Response.json({ message: '' }))],
    ['null response', () => Promise.resolve(Response.json(null))],
  ])('reports %s without a success fallback', async (_label, response) => {
    fetchMock.mockImplementation(response)
    wrapper = mount(App)
    await flushPromises()

    expect(wrapper.get('[role="alert"]').text()).not.toBe('')
    expect(wrapper.get('button').text()).toBe('Retry')
    expect(wrapper.text()).not.toContain('Loading')
    expect(wrapper.text()).not.toContain('Hello, World!')
  })

  it('recovers on retry and prevents duplicate in-flight requests', async () => {
    let respond!: (response: Response) => void
    fetchMock.mockRejectedValueOnce(new TypeError('Network unavailable'))
      .mockImplementationOnce(() => new Promise((resolve) => { respond = resolve }))
    wrapper = mount(App)
    await flushPromises()
    await wrapper.get('button').trigger('click')

    expect(wrapper.find('[role="alert"]').exists()).toBe(false)
    expect(wrapper.get('button').attributes('disabled')).toBeDefined()
    await wrapper.get('button').trigger('click')
    expect(fetchMock).toHaveBeenCalledTimes(2)

    respond(Response.json({ message: 'Hello, recovered!' }))
    await flushPromises()
    expect(wrapper.text()).toContain('Hello, recovered!')
    expect(wrapper.find('[role="alert"]').exists()).toBe(false)
  })

  it('cancels a request at five seconds and allows retry', async () => {
    vi.useFakeTimers()
    fetchMock.mockImplementation((_url, init) => new Promise((_resolve, reject) => {
      init?.signal?.addEventListener('abort', () => {
        reject(new DOMException('Aborted', 'AbortError'))
      })
    }))
    wrapper = mount(App)
    await vi.advanceTimersByTimeAsync(4999)
    expect(wrapper.find('[role="alert"]').exists()).toBe(false)
    await vi.advanceTimersByTimeAsync(1)

    expect(wrapper.get('[role="alert"]').text()).toContain('timed out')
    expect(wrapper.get('button').attributes('disabled')).toBeUndefined()
    expect(fetchMock.mock.calls[0]?.[1]?.signal?.aborted).toBe(true)
  })

  it('cancels its request and timer when unmounted', () => {
    vi.useFakeTimers()
    fetchMock.mockReturnValue(new Promise(() => {}))
    wrapper = mount(App)
    const signal = fetchMock.mock.calls[0]?.[1]?.signal
    wrapper.unmount()
    wrapper = undefined

    expect(signal?.aborted).toBe(true)
    expect(vi.getTimerCount()).toBe(0)
  })
})
