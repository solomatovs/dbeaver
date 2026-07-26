/*
 * DBeaver - Universal Database Manager
 * Copyright (C) 2010-2026 DBeaver Corp and others
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.jkiss.dbeaver.model.ai.registry;

import org.jkiss.code.Nullable;

/**
 * DMP: thread-bound user id used by per-user {@link AISettingsManager.AISettingsHolder}
 * implementations to resolve whose settings the current thread reads.
 * <p>
 * The web application binds the user at every AI entry point; AI engine internals that
 * hop threads (scheduled jobs, streaming callbacks) capture the current id and re-bind
 * it on the new thread via {@link #withUser}. In desktop (no custom holder) the context
 * is unused.
 */
public final class AISettingsUserContext {

    private static final ThreadLocal<String> CURRENT_USER = new ThreadLocal<>();

    private AISettingsUserContext() {
    }

    /**
     * Returns the user id bound to the current thread, or {@code null} if none.
     */
    @Nullable
    public static String getCurrentUserId() {
        return CURRENT_USER.get();
    }

    /**
     * Binds the given user id for the duration of the action (restores the previous
     * binding afterwards). A {@code null} id clears the binding.
     */
    public static void withUser(@Nullable String userId, Runnable action) {
        String previous = CURRENT_USER.get();
        bind(userId);
        try {
            action.run();
        } finally {
            bind(previous);
        }
    }

    private static void bind(@Nullable String userId) {
        if (userId == null) {
            CURRENT_USER.remove();
        } else {
            CURRENT_USER.set(userId);
        }
    }
}
