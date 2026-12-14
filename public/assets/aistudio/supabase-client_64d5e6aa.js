(function (global) {
  'use strict';

  const SUPABASE_URL = 'https://uiqpcvagmltgispgwrxk.supabase.co';
  const SUPABASE_ANON_KEY = 'sb_publishable_OnUMZy5b0U9fcF6ZVWvxHg_DmcK5lsm';

  function isConfigured() {
    return Boolean(
      SUPABASE_URL &&
      SUPABASE_ANON_KEY &&
      !SUPABASE_URL.includes('YOUR_') &&
      !SUPABASE_ANON_KEY.includes('YOUR_')
    );
  }

  function getRestHeaders(extra = {}) {
    return {
      apikey: SUPABASE_ANON_KEY,
      Authorization: `Bearer ${SUPABASE_ANON_KEY}`,
      'Content-Type': 'application/json',
      Prefer: 'return=representation',
      ...extra
    };
  }

  function getClient() {
    if (!isConfigured()) return null;
    if (global.supabase && typeof global.supabase.createClient === 'function') {
      if (!global.__PG88_SUPABASE_INSTANCE__) {
        global.__PG88_SUPABASE_INSTANCE__ = global.supabase.createClient(
          SUPABASE_URL,
          SUPABASE_ANON_KEY,
          {
            auth: {
              persistSession: false,
              autoRefreshToken: false
            }
          }
        );
      }
      return global.__PG88_SUPABASE_INSTANCE__;
    }
    return null;
  }

  async function sbSelect(table, query = 'select=*') {
    if (!isConfigured()) return [];
    const cleanQuery = String(query || 'select=*').replace(/^\?/, '');
    const url = `${SUPABASE_URL}/rest/v1/${encodeURIComponent(table)}?${cleanQuery}`;
    const res = await fetch(url, {
      method: 'GET',
      headers: getRestHeaders()
    });
    if (!res.ok) {
      const errText = await res.text().catch(() => '');
      throw new Error(`sbSelect [${table}] failed (${res.status}): ${errText}`);
    }
    return await res.json();
  }

  async function sbInsert(table, payload) {
    if (!isConfigured()) return null;
    const url = `${SUPABASE_URL}/rest/v1/${encodeURIComponent(table)}`;
    const res = await fetch(url, {
      method: 'POST',
      headers: getRestHeaders(),
      body: JSON.stringify(payload)
    });
    if (!res.ok) {
      const errText = await res.text().catch(() => '');
      throw new Error(`sbInsert [${table}] failed (${res.status}): ${errText}`);
    }
    return await res.json();
  }

  async function sbUpdate(table, filterQuery, payload) {
    if (!isConfigured()) return null;
    const cleanFilter = String(filterQuery || '').replace(/^\?/, '');
    const url = `${SUPABASE_URL}/rest/v1/${encodeURIComponent(table)}?${cleanFilter}`;
    const res = await fetch(url, {
      method: 'PATCH',
      headers: getRestHeaders(),
      body: JSON.stringify(payload)
    });
    if (!res.ok) {
      const errText = await res.text().catch(() => '');
      throw new Error(`sbUpdate [${table}] failed (${res.status}): ${errText}`);
    }
    return await res.json();
  }

  async function sbDelete(table, filterQuery) {
    if (!isConfigured()) return null;
    const cleanFilter = String(filterQuery || '').replace(/^\?/, '');
    const url = `${SUPABASE_URL}/rest/v1/${encodeURIComponent(table)}?${cleanFilter}`;
    const res = await fetch(url, {
      method: 'DELETE',
      headers: getRestHeaders()
    });
    if (!res.ok) {
      const errText = await res.text().catch(() => '');
      throw new Error(`sbDelete [${table}] failed (${res.status}): ${errText}`);
    }
    return true;
  }

  async function sbRpc(fnName, params = {}) {
    if (!isConfigured()) return null;
    const url = `${SUPABASE_URL}/rest/v1/rpc/${encodeURIComponent(fnName)}`;
    const res = await fetch(url, {
      method: 'POST',
      headers: getRestHeaders(),
      body: JSON.stringify(params || {})
    });
    if (!res.ok) {
      const errText = await res.text().catch(() => '');
      throw new Error(`sbRpc [${fnName}] failed (${res.status}): ${errText}`);
    }
    const contentType = res.headers.get('content-type') || '';
    if (contentType.includes('application/json')) {
      return await res.json();
    }
    return await res.text();
  }

  function subscribeRealtime(onChangeCallback) {
    const client = getClient();
    if (!client || typeof client.channel !== 'function' || typeof onChangeCallback !== 'function') {
      return null;
    }

    const channel = client
      .channel('pg88-realtime-sync-' + Date.now())
      .on(
        'postgres_changes',
        { event: '*', schema: 'public', table: 'profiles' },
        (payload) => onChangeCallback('profiles', payload)
      )
      .on(
        'postgres_changes',
        { event: '*', schema: 'public', table: 'transactions' },
        (payload) => onChangeCallback('transactions', payload)
      )
      .on(
        'postgres_changes',
        { event: '*', schema: 'public', table: 'game_history' },
        (payload) => onChangeCallback('game_history', payload)
      )
      .subscribe();

    return channel;
  }

  global.UpbetSupabase = {
    url: SUPABASE_URL,
    anonKey: SUPABASE_ANON_KEY,
    isConfigured,
    getClient,
    sbSelect,
    sbInsert,
    sbUpdate,
    sbDelete,
    sbRpc,
    subscribeRealtime
  };
})(window);