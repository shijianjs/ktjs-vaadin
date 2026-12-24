package io.github.shijianjs.ktjs.vaadin.avatargroup

/**
 * An avatar in the `items` array of `<vaadin-avatar-group>`.
 *
 * Every property is optional. When neither [img] nor [abbr] is set, initials are derived from
 * [name].
 */
external interface AvatarGroupItem {
    /** The name of the person. */
    var name: String?

    /** The abbreviated name rendered when [img] is not available. */
    var abbr: String?

    /** The URL of the avatar image. */
    var img: String?

    /** The index of the color palette entry used by the avatar. */
    var colorIndex: Double?

    /** A CSS class name added to the generated `<vaadin-avatar>` element. */
    var className: String?
}

/**
 * Localization of `<vaadin-avatar-group>`.
 *
 * Upstream declares `i18n` with this type in `vaadin-avatar-group-mixin.d.ts`.
 */
external interface AvatarGroupI18n : io.github.shijianjs.ktjs.vaadin.avatar.AvatarI18n {
    /** The singular and plural forms of the active users label. */
    var activeUsers: AvatarGroupActiveUsersI18n?

    /** Screen reader announcement when a user joins the group; `{user}` is replaced with the name or abbreviation. */
    var joined: String?

    /** Screen reader announcement when a user leaves the group; `{user}` is replaced with the name or abbreviation. */
    var left: String?
}

/** The `one` / `many` forms of [AvatarGroupI18n.activeUsers]. */
external interface AvatarGroupActiveUsersI18n {
    /** The label when exactly one user is active. Defaults to `Currently one active user`. */
    var one: String?

    /** The label when several users are active; `{count}` is replaced with the number of users. */
    var many: String?
}
